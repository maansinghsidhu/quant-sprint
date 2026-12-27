package com.northfield.quantsprint.ui.settings

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.quantsprint.BuildConfig
import com.northfield.quantsprint.R
import com.northfield.quantsprint.data.billing.BillingUiState
import com.northfield.quantsprint.data.local.ThemePreference
import com.northfield.quantsprint.data.local.UserPreferences
import com.northfield.quantsprint.data.remote.CloudSyncState
import com.northfield.quantsprint.ui.theme.LocalTerminalPalette
import com.northfield.quantsprint.ui.theme.tabularMonoStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    billing: BillingUiState,
    cloudSync: CloudSyncState,
    onLaunchBillingPlan: (Activity?, String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onSignInGoogle: (android.content.Context) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onToggleAutoSubmit: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val palette = LocalTerminalPalette.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
        )

        // Pro Paywall Card (Google Play Billing v8)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                .border(
                    width = if (preferences.isProEffective) 1.5.dp else 1.dp,
                    color = if (preferences.isProEffective) palette.emerald else palette.hairline,
                    shape = RoundedCornerShape(12.dp),
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_pro_card_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = if (preferences.isProEffective) {
                        stringResource(R.string.settings_pro_active)
                    } else {
                        stringResource(R.string.settings_pro_free)
                    },
                    style = tabularMonoStyle(12, FontWeight.Bold),
                    color = if (preferences.isProEffective) palette.emerald else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("pro_status_badge"),
                )
            }

            billing.offers.forEach { offer ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (offer.isBestValue) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            },
                            RoundedCornerShape(10.dp),
                        )
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (offer.isBestValue) "${offer.title} · BEST VALUE" else offer.title,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = offer.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = { onLaunchBillingPlan(activity, offer.productId) },
                        modifier = Modifier.testTag("btn_plan_${offer.productId}"),
                    ) {
                        Text(offer.formattedPrice, style = tabularMonoStyle(13))
                    }
                }
            }

            billing.statusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.settings_restore_purchases))
            }

            if (BuildConfig.DEBUG) {
                HorizontalDivider(color = palette.hairline)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = stringResource(R.string.settings_pro_preview_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.settings_pro_preview_desc),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = preferences.proPreviewEnabled,
                        onCheckedChange = onToggleProPreview,
                        modifier = Modifier.testTag("pro_preview_switch"),
                    )
                }
            }
        }

        // Optional Multi-Tenant Cloud Sync
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_cloud_sync_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = cloudSync.signedInEmail ?: if (cloudSync.isFirebaseConfigured) {
                    "Optional Google sign-in · Core drills stay 100% offline"
                } else {
                    "Offline workspace active (Firebase config optional)"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            cloudSync.statusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (cloudSync.signedInUid == null) {
                    OutlinedButton(
                        onClick = { onSignInGoogle(context) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_google_signin"),
                    ) {
                        Text(stringResource(R.string.settings_sign_in_google))
                    }
                } else {
                    Button(
                        onClick = onSyncNow,
                        enabled = !cloudSync.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_sync_now"),
                    ) {
                        Text(stringResource(R.string.settings_sync_now))
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("btn_sign_out"),
                    ) {
                        Text(stringResource(R.string.settings_sign_out))
                    }
                }
            }
        }

        // Instrument Preferences
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_prefs_title),
                style = MaterialTheme.typography.titleMedium,
            )

            PreferenceToggleRow(
                title = stringResource(R.string.settings_auto_submit),
                checked = preferences.autoSubmitExact,
                tag = "switch_auto_submit",
                onCheckedChange = onToggleAutoSubmit,
            )
            PreferenceToggleRow(
                title = stringResource(R.string.settings_haptics),
                checked = preferences.hapticsEnabled,
                tag = "switch_haptics",
                onCheckedChange = onToggleHaptics,
            )
            PreferenceToggleRow(
                title = stringResource(R.string.settings_dynamic_color),
                checked = preferences.dynamicColorEnabled,
                tag = "switch_dynamic_color",
                onCheckedChange = onToggleDynamicColor,
            )

            Text(
                text = stringResource(R.string.settings_theme_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ThemePreference.entries.forEach { theme ->
                    FilterChip(
                        selected = preferences.themePreference == theme,
                        onClick = { onSelectTheme(theme) },
                        label = {
                            Text(
                                theme.name.lowercase(Locale.US).replaceFirstChar { it.titlecase(Locale.US) },
                            )
                        },
                        modifier = Modifier.testTag("theme_${theme.name.lowercase(Locale.US)}"),
                    )
                }
            }

            HorizontalDivider(color = palette.hairline)
            TextButton(
                onClick = onOpenPrivacyPolicy,
                modifier = Modifier.testTag("btn_privacy_policy"),
            ) {
                Text(stringResource(R.string.settings_privacy_policy))
            }
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}
