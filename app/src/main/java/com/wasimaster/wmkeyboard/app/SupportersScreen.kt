package com.wasimaster.wmkeyboard.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Supporters & donation promo removed in Mystx UPI Edition.
 * Preserves MIT attribution for WM Keyboard (Copyright (c) 2026 Wasi Master).
 */
@Composable
internal fun SupportersScreen() {
    Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
        Text(
            text = "Mystx UPI Edition",
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Keyboard engine based on WM Keyboard (MIT License, Copyright (c) 2026 Wasi Master).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
