package com.wasimaster.wmkeyboard.ime.mystx

import androidx.compose.runtime.Immutable

@Immutable
data class MystxCommandSuggestion(
    val trigger: String,
    val label: String,
    val isExplain: Boolean = false,
)

data class MystxTriggerMatch(
    val startOffsetInBeforeCursor: Int,
    val endOffsetInBeforeCursor: Int,
    val rawToken: String,
    val trigger: String,
    val queryText: String,
    val explicitTargetLanguage: String? = null,
    val isExplain: Boolean = false,
)

@Immutable
data class MystxInlineExplainState(
    val sourceText: String,
    val result: String? = null,
    val loading: Boolean = false,
    val error: String? = null,
)

sealed interface MystxExecuteOutcome {
    data class Success(
        val text: String,
        val isExplain: Boolean = false,
        val explainResult: String? = null,
    ) : MystxExecuteOutcome

    data class Error(val message: String) : MystxExecuteOutcome
}

@Immutable
data class MystxImeUiState(
    val suggestions: List<MystxCommandSuggestion> = emptyList(),
    val menuOpen: Boolean = false,
    val busy: Boolean = false,
    val busyLabel: String? = null,
    val error: String? = null,
    val explain: MystxInlineExplainState? = null,
) {
    val hasStripContent: Boolean
        get() = busy || error != null || suggestions.isNotEmpty()
}

/**
 * Pure Kotlin parser for trailing Mystx triggers in text before the caret.
 * Supports both `'/'` and the user-configured Mystx trigger prefix (default `'?'`),
 * guards password fields, and avoids false triggers inside URLs or inline punctuation.
 */
object MystxCommandParser {
    private const val MAX_TRIGGER_BODY_LENGTH = 50
    private const val TRANSLATE_PREFIX = "translate:"

    data class PartialTrigger(
        val startOffset: Int,
        val endOffset: Int,
        val prefix: Char,
        val token: String,
        val query: String,
    )

    fun extractPartialTrigger(
        beforeCursor: CharSequence,
        configuredPrefix: String = "?",
        isPasswordField: Boolean = false,
    ): PartialTrigger? {
        if (isPasswordField || beforeCursor.isEmpty()) return null
        if (beforeCursor.last().isWhitespace()) return null

        var tokenStart = beforeCursor.length
        while (tokenStart > 0 && !beforeCursor[tokenStart - 1].isWhitespace()) {
            tokenStart--
        }
        val token = beforeCursor.subSequence(tokenStart, beforeCursor.length).toString()
        if (token.isEmpty()) return null

        val prefixChar = token[0]
        if (!isSupportedPrefixChar(prefixChar, configuredPrefix)) return null

        // Doubled prefixes such as "??" or "//" are punctuation or comments, not triggers.
        if (token.length >= 2 && token[1] == prefixChar) return null
        // Reject file/URL path segments such as "/etc/hosts".
        if (prefixChar == '/' && token.indexOf('/', startIndex = 1) >= 0) return null

        val query = token.substring(1)
        if (query.length > MAX_TRIGGER_BODY_LENGTH) return null
        if (query.any { it.isWhitespace() }) return null

        return PartialTrigger(
            startOffset = tokenStart,
            endOffset = beforeCursor.length,
            prefix = prefixChar,
            token = token,
            query = query,
        )
    }

    fun matchCompleteTrigger(
        beforeCursor: CharSequence,
        configuredPrefix: String = "?",
        enabledTriggers: Collection<String>,
        isPasswordField: Boolean = false,
        requireUnambiguous: Boolean = true,
    ): MystxTriggerMatch? {
        val partial = extractPartialTrigger(beforeCursor, configuredPrefix, isPasswordField) ?: return null
        val query = partial.query
        if (query.isEmpty()) return null

        val normalizedQuery = query.lowercase()
        val enabledBodies = enabledTriggers
            .asSequence()
            .filter { it.length > 1 }
            .map { it.substring(1).lowercase() }
            .toList()

        val hasLongerAmbiguousMatch = requireUnambiguous &&
            enabledBodies.any { it.length > normalizedQuery.length && it.startsWith(normalizedQuery) }
        if (hasLongerAmbiguousMatch) return null

        val preceding = beforeCursor.subSequence(0, partial.startOffset).toString().trim()

        if (normalizedQuery == "explain") {
            return MystxTriggerMatch(
                startOffsetInBeforeCursor = partial.startOffset,
                endOffsetInBeforeCursor = partial.endOffset,
                rawToken = partial.token,
                trigger = partial.token,
                queryText = preceding,
                isExplain = true,
            )
        }

        if (normalizedQuery.startsWith(TRANSLATE_PREFIX)) {
            val langCode = query.substring(TRANSLATE_PREFIX.length)
            if (isValidTranslateCode(langCode)) {
                return MystxTriggerMatch(
                    startOffsetInBeforeCursor = partial.startOffset,
                    endOffsetInBeforeCursor = partial.endOffset,
                    rawToken = partial.token,
                    trigger = partial.token,
                    queryText = preceding,
                    explicitTargetLanguage = langCode,
                )
            }
        }

        val matchedBody = enabledBodies.firstOrNull { it == normalizedQuery } ?: return null
        return MystxTriggerMatch(
            startOffsetInBeforeCursor = partial.startOffset,
            endOffsetInBeforeCursor = partial.endOffset,
            rawToken = partial.token,
            trigger = "${partial.prefix}$matchedBody",
            queryText = preceding,
            explicitTargetLanguage = null,
            isExplain = false,
        )
    }

    private fun isSupportedPrefixChar(ch: Char, configuredPrefix: String): Boolean {
        val customChar = configuredPrefix.firstOrNull()?.takeIf {
            configuredPrefix.length == 1 && !it.isLetterOrDigit() && !it.isWhitespace()
        } ?: '?'
        return ch == '/' || ch == customChar || ch == '?'
    }

    private fun isValidTranslateCode(code: String): Boolean =
        code.length in 2..5 &&
            code.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' } &&
            code.any { it in 'a'..'z' || it in 'A'..'Z' }
}

/**
 * Bridge registered by `:app` on Application startup so `:feature:ime` stays decoupled
 * from Firebase, API clients, and Mystx stores.
 */
object MystxImeBridge {
    interface Handler {
        fun triggerPrefix(): String
        fun enabledTriggers(): List<String>
        fun suggestions(prefixChar: Char, query: String): List<MystxCommandSuggestion>
        fun commandsPickerList(): List<MystxCommandSuggestion>
        fun isReplacerOrLocalCommand(trigger: String): Boolean
        suspend fun executeCommand(
            trigger: String,
            queryText: String,
            targetPackage: String?,
            explicitTargetLang: String?,
        ): MystxExecuteOutcome

        suspend fun explainText(text: String): MystxExecuteOutcome
    }

    @Volatile
    var handler: Handler? = null

    /** Registered by `:app` so Direct Boot unlock in the IME can lazy-init the handler without depending on `:app`. */
    @Volatile
    var bridgeInitializer: (() -> Unit)? = null
}

/**
 * UI action sink bound to the active [com.wasimaster.wmkeyboard.ime.WMKeyboardService] instance
 * and reset in `onDestroy()` to prevent service leaks.
 */
object MystxImeActions {
    interface Actions {
        fun onMenuToggle()
        fun onSuggestionTap(trigger: String)
        fun onCancelInFlight()
        fun onClearError()
        fun onExplainSelection()
        fun onShowCommands()
        fun onOpenMystxApp()
        fun onCopyExplain()
        fun onInsertExplain()
        fun onCloseExplain()
    }

    val NOOP: Actions = object : Actions {
        override fun onMenuToggle() = Unit
        override fun onSuggestionTap(trigger: String) = Unit
        override fun onCancelInFlight() = Unit
        override fun onClearError() = Unit
        override fun onExplainSelection() = Unit
        override fun onShowCommands() = Unit
        override fun onOpenMystxApp() = Unit
        override fun onCopyExplain() = Unit
        override fun onInsertExplain() = Unit
        override fun onCloseExplain() = Unit
    }

    @Volatile
    var handler: Actions = NOOP
}
