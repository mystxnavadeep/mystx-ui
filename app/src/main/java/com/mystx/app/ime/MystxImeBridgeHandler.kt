package com.mystx.app.ime

import android.content.Context
import com.mystx.app.api.ApiClientUtils
import com.mystx.app.api.GeminiClient
import com.mystx.app.api.OpenAICompatibleClient
import com.mystx.app.manager.CommandManager
import com.mystx.app.manager.CommandStudioStore
import com.mystx.app.manager.KeyManager
import com.mystx.app.manager.StatsManager
import com.mystx.app.model.Command
import com.mystx.app.model.CommandType
import com.mystx.app.model.HistoryManager
import com.mystx.app.model.PrefKeys
import com.mystx.app.model.PromptPlaceholders
import com.mystx.app.model.RichCommand
import com.mystx.app.service.CommandOutcome
import com.mystx.app.service.ErrorMessages
import com.mystx.app.service.runTextCommand
import com.wasimaster.wmkeyboard.R
import com.wasimaster.wmkeyboard.ime.mystx.MystxCommandSuggestion
import com.wasimaster.wmkeyboard.ime.mystx.MystxExecuteOutcome
import com.wasimaster.wmkeyboard.ime.mystx.MystxImeBridge
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

/**
 * Concrete `:app` bridge implementing [MystxImeBridge.Handler] using shared
 * [KeyManager], [StatsManager], [CommandManager], [CommandStudioStore], and
 * [runTextCommand].
 */
class MystxImeBridgeHandler(
    private val context: Context,
    private val keyManager: KeyManager,
    private val statsManager: StatsManager,
) : MystxImeBridge.Handler {

    private val appContext: Context = context.applicationContext
    private val commandManager = CommandManager(appContext)
    private val commandStudioStore = CommandStudioStore(appContext, commandManager)
    private val geminiClient = GeminiClient()
    private val openAIClient = OpenAICompatibleClient()

    override fun triggerPrefix(): String = commandManager.getTriggerPrefix()

    override fun enabledTriggers(): List<String> {
        val activePrefix = triggerPrefix()
        val stored = commandStudioStore.getRichCommands()
            .asSequence()
            .filter { it.enabled && it.trigger.isNotBlank() }
            .map { it.trigger }
            .toList()
        val explain = "${activePrefix}explain"
        return if (stored.any { it.substring(1).equals("explain", ignoreCase = true) }) {
            stored
        } else {
            listOf(explain) + stored
        }
    }

    override fun suggestions(prefixChar: Char, query: String): List<MystxCommandSuggestion> {
        val q = query.lowercase(Locale.ROOT)
        val builtList = buildAllSuggestions(prefixChar)
        return builtList
            .filter { item ->
                q.isEmpty() || item.trigger.substring(1).lowercase(Locale.ROOT).startsWith(q)
            }
            .take(MAX_SUGGESTIONS)
    }

    override fun commandsPickerList(): List<MystxCommandSuggestion> {
        val activeChar = triggerPrefix().firstOrNull() ?: '?'
        return buildAllSuggestions(activeChar)
    }

    override fun isReplacerOrLocalCommand(trigger: String): Boolean {
        val bare = stripPrefix(trigger).lowercase(Locale.ROOT)
        if (bare in LOCAL_SYSTEM_COMMANDS) return true
        val activeTrigger = "${triggerPrefix()}$bare"
        val rich = commandStudioStore.getRichCommands().firstOrNull {
            it.trigger.equals(activeTrigger, ignoreCase = true)
        }
        return rich?.type == CommandType.TEXT_REPLACER
    }

    override suspend fun executeCommand(
        trigger: String,
        queryText: String,
        targetPackage: String?,
        explicitTargetLang: String?,
    ): MystxExecuteOutcome = withContext(Dispatchers.IO) {
        val bare = stripPrefix(trigger)
        if (bare.equals("explain", ignoreCase = true)) {
            return@withContext explainText(queryText)
        }

        if (!keyManager.keystoreAvailable && !isReplacerOrLocalCommand(trigger)) {
            return@withContext MystxExecuteOutcome.Error(
                appContext.getString(R.string.keys_keystore_error)
            )
        }

        val activePrefix = triggerPrefix()
        val activeTrigger = "$activePrefix$bare"
        val rich = resolveRichCommand(activeTrigger, bare, explicitTargetLang)
            ?: return@withContext MystxExecuteOutcome.Error("Unknown command: $trigger")

        if (!rich.enabled) {
            return@withContext MystxExecuteOutcome.Error("Command is disabled: $trigger")
        }

        if (rich.type == CommandType.TEXT_REPLACER) {
            statsManager.recordUsage(rich.trigger)
            return@withContext MystxExecuteOutcome.Success(text = rich.promptTemplate)
        }

        val requiresInput = queryText.isBlank() &&
            !bare.equals("reply", ignoreCase = true) &&
            !PromptPlaceholders.requiresText(rich.promptTemplate)
        if (requiresInput && bare.lowercase(Locale.ROOT) !in LOCAL_SYSTEM_COMMANDS && !bare.equals("reply", ignoreCase = true)) {
            return@withContext MystxExecuteOutcome.Error("Type some text before $trigger")
        }

        val lang = explicitTargetLang ?: PromptPlaceholders.languageFromTrigger(rich.trigger)
        val sanitizedTemplate = rich.promptTemplate.replace(
            "{screen_text}",
            "the text in the input field",
        )
        val renderedPrompt = PromptPlaceholders.render(
            sanitizedTemplate,
            PromptPlaceholders.Context(
                text = queryText,
                language = lang,
                app = targetPackage,
            ),
        )

        val outcome = try {
            val cached = HistoryManager.findCachedResponse(appContext, queryText, rich.trigger, false)
            if (cached != null) {
                CommandOutcome.Success(cached)
            } else {
                withTimeout(REQUEST_TIMEOUT_MS) {
                    runTextCommand(
                        context = appContext,
                        keyManager = keyManager,
                        geminiClient = geminiClient,
                        openAIClient = openAIClient,
                        prompt = renderedPrompt,
                        text = queryText.ifBlank { "Generate a concise, helpful response." },
                        modelOverride = rich.modelOverride,
                        temperatureOverride = rich.temperature,
                    )
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (err: Exception) {
            val safe = ApiClientUtils.redactSecrets(err.message.orEmpty())
            CommandOutcome.Failure(appContext.getString(ErrorMessages.map(safe)))
        }

        when (outcome) {
            is CommandOutcome.Success -> {
                statsManager.recordUsage(rich.trigger)
                HistoryManager.addEntry(appContext, queryText, rich.trigger, outcome.text, false)
                MystxExecuteOutcome.Success(text = outcome.text)
            }
            is CommandOutcome.Refusal -> MystxExecuteOutcome.Error(
                appContext.getString(R.string.error_safety_blocked)
            )
            is CommandOutcome.Unavailable -> MystxExecuteOutcome.Error(
                ApiClientUtils.redactSecrets(outcome.message)
            )
            is CommandOutcome.Failure -> MystxExecuteOutcome.Error(
                ApiClientUtils.redactSecrets(outcome.message)
            )
        }
    }

    override suspend fun explainText(text: String): MystxExecuteOutcome = withContext(Dispatchers.IO) {
        val bounded = text.trim().take(MAX_EXPLAIN_INPUT_CHARS)
        if (bounded.isEmpty()) {
            return@withContext MystxExecuteOutcome.Error("Nothing to explain.")
        }
        val settingsPrefs = appContext.getSharedPreferences("settings", Context.MODE_PRIVATE)
        val explainLang = settingsPrefs.getString(PrefKeys.EXPLAIN_LANGUAGE, "Tenglish") ?: "Tenglish"

        val cached = HistoryManager.findCachedResponse(appContext, bounded, "QuickExplain", isSelection = true)
        if (!cached.isNullOrBlank()) {
            return@withContext MystxExecuteOutcome.Success(
                text = cached,
                isExplain = true,
                explainResult = cached,
            )
        }

        val prompt = """
            Analyze the provided text.
            If it is a single word or short phrase (like a name, URL, or domain), provide its meaning or identify what it is.
            If it is a question, provide a concise answer.
            Please respond natively in $explainLang.
        """.trimIndent()

        val outcome = try {
            withTimeout(REQUEST_TIMEOUT_MS) {
                runTextCommand(
                    context = appContext,
                    keyManager = keyManager,
                    geminiClient = geminiClient,
                    openAIClient = openAIClient,
                    prompt = prompt,
                    text = bounded,
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (err: Exception) {
            val safe = ApiClientUtils.redactSecrets(err.message.orEmpty())
            CommandOutcome.Failure(appContext.getString(ErrorMessages.map(safe)))
        }

        when (outcome) {
            is CommandOutcome.Success -> {
                if (outcome.text.isNotBlank()) {
                    HistoryManager.addEntry(appContext, bounded, "QuickExplain", outcome.text, true)
                }
                statsManager.recordUsage("explain")
                MystxExecuteOutcome.Success(
                    text = outcome.text,
                    isExplain = true,
                    explainResult = outcome.text,
                )
            }
            is CommandOutcome.Refusal -> MystxExecuteOutcome.Error(
                appContext.getString(R.string.error_safety_blocked)
            )
            is CommandOutcome.Unavailable -> MystxExecuteOutcome.Error(
                ApiClientUtils.redactSecrets(outcome.message)
            )
            is CommandOutcome.Failure -> MystxExecuteOutcome.Error(
                ApiClientUtils.redactSecrets(outcome.message)
            )
        }
    }

    private fun buildAllSuggestions(prefixChar: Char): List<MystxCommandSuggestion> {
        val enabled = commandStudioStore.getRichCommands()
            .filter { it.enabled && it.trigger.length > 1 }
            .map { cmd ->
                val bare = cmd.trigger.substring(1)
                MystxCommandSuggestion(
                    trigger = "$prefixChar$bare",
                    label = cmd.promptTemplate.take(36),
                    isExplain = bare.equals("explain", ignoreCase = true),
                )
            }
        val explainItem = MystxCommandSuggestion(
            trigger = "${prefixChar}explain",
            label = "Explain selected or typed text",
            isExplain = true,
        )
        val merged = buildList {
            if (enabled.none { it.isExplain }) add(explainItem)
            addAll(enabled)
        }
        return merged.distinctBy { it.trigger.lowercase(Locale.ROOT) }
    }

    private fun resolveRichCommand(
        activeTrigger: String,
        bare: String,
        explicitTargetLang: String?,
    ): RichCommand? {
        val existing = commandStudioStore.getRichCommands().firstOrNull {
            it.trigger.equals(activeTrigger, ignoreCase = true)
        }
        if (existing != null) return existing
        if (bare.startsWith("translate:", ignoreCase = true) && !explicitTargetLang.isNullOrBlank()) {
            return commandStudioStore.getRichForCommand(
                Command(
                    trigger = activeTrigger,
                    prompt = "Translate the text into language '$explicitTargetLang'. Output only the translation.",
                    isBuiltIn = true,
                    type = CommandType.AI,
                )
            )
        }
        return null
    }

    private fun stripPrefix(trigger: String): String =
        if (trigger.isNotEmpty() && !trigger[0].isLetterOrDigit()) trigger.substring(1) else trigger

    private companion object {
        const val REQUEST_TIMEOUT_MS = 90_000L
        const val MAX_SUGGESTIONS = 8
        const val MAX_EXPLAIN_INPUT_CHARS = 4_000
        val LOCAL_SYSTEM_COMMANDS = setOf("undo", "copy", "cut", "paste", "replace")
    }
}
