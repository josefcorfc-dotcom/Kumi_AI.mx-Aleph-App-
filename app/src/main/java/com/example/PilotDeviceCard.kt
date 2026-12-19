package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PilotDeviceSummaryCard(
    pilotDevice: PilotDeviceConfig,
    runtimeDevice: RuntimeDeviceProfile,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMatch = runtimeDevice.isExactPilotMatch(pilotDevice)
    val badgeColor = if (isMatch) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pilot_device_summary_card")
            .clickable(onClick = onOpenDetails),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = stringResource(R.string.cd_pilot_device_icon),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "${pilotDevice.brand} ${pilotDevice.model} (${pilotDevice.deviceCode})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${pilotDevice.os} • API ${pilotDevice.androidApi} • ${pilotDevice.abiExpected}",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${pilotDevice.apkVariant} • NDK ${pilotDevice.ndkVersion}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Badge(containerColor = badgeColor) {
                Text(
                    text = if (isMatch) {
                        stringResource(R.string.pilot_status_match)
                    } else {
                        stringResource(R.string.pilot_status_host)
                    },
                    fontSize = 10.sp,
                    color = if (isMatch) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onTertiary
                )
            }
        }
    }
}

@Composable
fun PilotDeviceDetailCard(
    pilotDevice: PilotDeviceConfig,
    runtimeDevice: RuntimeDeviceProfile,
    onCopiedJson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showRawJson by remember { mutableStateOf(false) }
    val prettyJson = remember(pilotDevice) { pilotDevice.toPrettyJson() }
    val isExactMatch = runtimeDevice.isExactPilotMatch(pilotDevice)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pilot_device_detail_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = stringResource(R.string.cd_pilot_device_icon),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.pilot_device_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Badge(
                    containerColor = if (isExactMatch) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    }
                ) {
                    Text(
                        text = if (isExactMatch) {
                            stringResource(R.string.pilot_status_verified)
                        } else {
                            stringResource(R.string.pilot_status_host)
                        },
                        fontSize = 10.sp,
                        color = if (isExactMatch) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onTertiary
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PilotSpecRow(stringResource(R.string.pilot_label_brand_model), "${pilotDevice.brand} ${pilotDevice.model}")
                    PilotSpecRow(stringResource(R.string.pilot_label_device_code), pilotDevice.deviceCode)
                    PilotSpecRow(stringResource(R.string.pilot_label_os), "${pilotDevice.os} (Android ${pilotDevice.androidVersion} / API ${pilotDevice.androidApi})")
                    PilotSpecRow(stringResource(R.string.pilot_label_software), pilotDevice.softwareVersion)
                    PilotSpecRow(stringResource(R.string.pilot_label_abi), pilotDevice.abiExpected)
                    PilotSpecRow(stringResource(R.string.pilot_label_apk_variant), pilotDevice.apkVariant)
                    PilotSpecRow(
                        stringResource(R.string.pilot_label_native),
                        if (pilotDevice.nativeEnabled) stringResource(R.string.pilot_native_enabled) else stringResource(R.string.pilot_native_disabled)
                    )
                    PilotSpecRow(stringResource(R.string.pilot_label_ndk), pilotDevice.ndkVersion)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Memory,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.pilot_runtime_check_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                RuntimeCheckRow(
                    label = stringResource(R.string.pilot_check_brand),
                    actual = runtimeDevice.brand.ifBlank { "unknown" },
                    matches = runtimeDevice.matchesBrand(pilotDevice)
                )
                RuntimeCheckRow(
                    label = stringResource(R.string.pilot_check_device),
                    actual = "${runtimeDevice.model} (${runtimeDevice.device})".trim(),
                    matches = runtimeDevice.matchesDeviceCode(pilotDevice)
                )
                RuntimeCheckRow(
                    label = stringResource(R.string.pilot_check_api),
                    actual = "Android ${runtimeDevice.androidRelease} (API ${runtimeDevice.apiLevel})",
                    matches = runtimeDevice.matchesApi(pilotDevice)
                )
                RuntimeCheckRow(
                    label = stringResource(R.string.pilot_check_abi),
                    actual = runtimeDevice.primaryAbi,
                    matches = runtimeDevice.matchesAbi(pilotDevice)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showRawJson = !showRawJson },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("toggle_pilot_json_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeveloperBoard,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (showRawJson) {
                            stringResource(R.string.pilot_hide_json)
                        } else {
                            stringResource(R.string.pilot_view_json)
                        },
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("pilotDevice", prettyJson))
                        onCopiedJson(context.getString(R.string.pilot_json_copied))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("copy_pilot_device_json_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.pilot_copy_json),
                        maxLines = 1
                    )
                }
            }

            AnimatedVisibility(visible = showRawJson) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = prettyJson,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PilotSpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Composable
private fun RuntimeCheckRow(label: String, actual: String, matches: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (matches) Icons.Default.CheckCircle else Icons.Default.Info,
            contentDescription = if (matches) {
                stringResource(R.string.cd_check_passed)
            } else {
                stringResource(R.string.cd_check_different)
            },
            tint = if (matches) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.32f)
        )
        Text(
            text = actual,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.68f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
