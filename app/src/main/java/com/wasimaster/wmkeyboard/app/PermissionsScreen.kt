package com.wasimaster.wmkeyboard.app

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.wasimaster.wmkeyboard.R
import com.wasimaster.wmkeyboard.core.location.LocationAccess
import com.wasimaster.wmkeyboard.core.netlog.OfflineBuild
import com.wasimaster.wmkeyboard.core.settings.SettingsRepository

/**
 * Privacy -> Permissions: Play-Protect & UPI-safe runtime and install permissions.
 */
@Composable
internal fun PermissionsSettings(@Suppress("UNUSED_PARAMETER") repository: SettingsRepository) {
    Spacer(Modifier.height(12.dp))
    val locationDeclared = LocationAccess.declared(LocalContext.current)

    SettingsGroup(
        stringResource(R.string.privacy_permissions_runtime_group_title),
        info = stringResource(R.string.privacy_permissions_intro_info),
    ) {
        item {
            RuntimePermissionRow(
                R.string.privacy_permissions_mic_title,
                R.string.privacy_permissions_mic_subtitle,
                PermissionDisclosures.MICROPHONE,
            )
        }
        item {
            RuntimePermissionRow(
                R.string.privacy_permissions_camera_title,
                R.string.privacy_permissions_camera_subtitle,
                PermissionDisclosures.CAMERA,
            )
        }
        item(visible = locationDeclared) {
            RuntimePermissionRow(
                R.string.privacy_permissions_location_title,
                R.string.privacy_permissions_location_subtitle,
                PermissionDisclosures.LOCATION,
            )
        }
        item {
            RuntimePermissionRow(
                R.string.privacy_permissions_calendar_title,
                R.string.privacy_permissions_calendar_subtitle,
                PermissionDisclosures.CALENDAR,
            )
        }
        item {
            RuntimePermissionRow(
                R.string.privacy_permissions_calendar_write_title,
                R.string.privacy_permissions_calendar_write_subtitle,
                PermissionDisclosures.CALENDAR_WRITE,
            )
        }
        item(visible = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            RuntimePermissionRow(
                R.string.privacy_permissions_nearby_title,
                R.string.privacy_permissions_nearby_subtitle,
                PermissionDisclosures.NEARBY_WIFI,
            )
        }
    }

    SettingsGroup(
        stringResource(R.string.privacy_permissions_install_group_title),
        info = stringResource(R.string.privacy_permissions_footer_info),
        level = SettingLevel.ADVANCED,
    ) {
        item(visible = !OfflineBuild.isThisBuild, waitsOnSetting = false) {
            InstallPermissionRow(
                R.string.privacy_permissions_internet_title,
                R.string.privacy_permissions_internet_subtitle,
            )
        }
        item {
            InstallPermissionRow(
                R.string.privacy_permissions_network_state_title,
                R.string.privacy_permissions_network_state_subtitle,
            )
        }
        item {
            InstallPermissionRow(
                R.string.privacy_permissions_vibrate_title,
                R.string.privacy_permissions_vibrate_subtitle,
            )
        }
        item {
            InstallPermissionRow(
                R.string.privacy_permissions_biometric_title,
                R.string.privacy_permissions_biometric_subtitle,
            )
        }
    }
}

private fun appDetailsIntent(context: Context) =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        .setData("package:${context.packageName}".toUri())

@Composable
private fun RuntimePermissionRow(
    @StringRes title: Int,
    @StringRes subtitle: Int,
    disclosure: PermissionDisclosure,
) {
    val context = LocalContext.current
    val granted = rememberGrantState {
        ContextCompat.checkSelfPermission(it, disclosure.permission) ==
            PackageManager.PERMISSION_GRANTED
    }
    val request = rememberDisclosedPermissionRequest(disclosure) {}
    NavRow(
        title,
        stringResource(subtitle),
        value = statusLabel(granted),
    ) {
        if (granted) {
            runCatching { context.startActivity(appDetailsIntent(context)) }
        } else {
            request()
        }
    }
}

@Composable
private fun InstallPermissionRow(@StringRes title: Int, @StringRes subtitle: Int) {
    WmRow(
        title = stringResource(title),
        subtitle = stringResource(subtitle),
        icon = SettingsRowIcons[title],
        highlightKey = title,
        trailing = {
            Text(
                stringResource(R.string.privacy_permissions_status_install),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
}

@Composable
private fun statusLabel(granted: Boolean): String = stringResource(
    if (granted) {
        R.string.privacy_permissions_status_granted
    } else {
        R.string.privacy_permissions_status_not_granted
    },
)
