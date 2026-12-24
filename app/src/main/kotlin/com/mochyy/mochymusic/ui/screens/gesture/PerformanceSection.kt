/*
 * Yume's performance settings section, adapted from BitChord (GPL-3.0) by
 * kushagrasinghx: https://github.com/kushagrasinghx/BitChord
 * (ui/screens/SettingsSheet.kt performance group, AppSettings high performance
 * mode and display refresh-rate selection). The battery warning, settings
 * hand-off and confirmation flow follow BitChord; the card layout uses Yume's
 * customise page components.
 */

package com.mochyy.mochymusic.ui.screens.gesture

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.DisableBlurKey
import com.mochyy.mochymusic.constants.ElementBlurKey
import com.mochyy.mochymusic.constants.EnableElementBlurAnimatorKey
import com.mochyy.mochymusic.constants.HighPerformanceModeKey
import com.mochyy.mochymusic.constants.LiquidGlassPerformanceKey
import com.mochyy.mochymusic.constants.PerformanceRefreshRateKey
import com.mochyy.mochymusic.ui.component.AppSwitch
import com.mochyy.mochymusic.ui.component.LiquidGlassMode
import com.mochyy.mochymusic.ui.performance.DefaultPerformanceRefreshRate
import com.mochyy.mochymusic.ui.performance.resolvePerformanceRefreshRate
import com.mochyy.mochymusic.ui.performance.supportedPerformanceRefreshRates
import com.mochyy.mochymusic.ui.screens.audiolab.LabColors
import com.mochyy.mochymusic.ui.theme.RoundedCornerShape
import com.mochyy.mochymusic.ui.theme.squarable
import com.mochyy.mochymusic.utils.rememberEnumPreference
import com.mochyy.mochymusic.utils.rememberPreference

private val RefreshRatePillShape by squarable { RoundedCornerShape(14.dp) }

// high performance mode: full animations and blur, and the refresh rate the window asks for while it is on
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PerformanceSection(modifier: Modifier = Modifier) {
    val (highPerformanceMode, onHighPerformanceMode) = rememberPreference(HighPerformanceModeKey, defaultValue = false)
    val (performanceRefreshRate, onPerformanceRefreshRate) = rememberPreference(
        PerformanceRefreshRateKey,
        defaultValue = DefaultPerformanceRefreshRate,
    )
    // full animations, element blur, glass blur and full glass quality are what high performance mode turns on
    val (_, onAnimations) = rememberPreference(EnableElementBlurAnimatorKey, defaultValue = true)
    val (_, onElementBlur) = rememberPreference(ElementBlurKey, defaultValue = true)
    val (_, onDisableBlur) = rememberPreference(DisableBlurKey, defaultValue = false)
    val (_, onGlassPerformance) = rememberEnumPreference(LiquidGlassPerformanceKey, defaultValue = LiquidGlassMode.FULL)

    val display = LocalView.current.display
    val supportedRefreshRates = remember(display) { display.supportedPerformanceRefreshRates() }
    val selectedPerformanceRefreshRate = remember(display, performanceRefreshRate) {
        display.resolvePerformanceRefreshRate(performanceRefreshRate)
    }
    LaunchedEffect(selectedPerformanceRefreshRate, performanceRefreshRate) {
        if (selectedPerformanceRefreshRate != performanceRefreshRate) {
            onPerformanceRefreshRate(selectedPerformanceRefreshRate)
        }
    }

    val context = LocalContext.current
    var showWarning by remember { mutableStateOf(false) }
    var showConfirmation by remember { mutableStateOf(false) }
    val batterySettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        showConfirmation = true
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(11.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CardShape)
                .background(LabColors.Card)
                .clickable {
                    if (highPerformanceMode) onHighPerformanceMode(false) else showWarning = true
                }
                .padding(start = CardTextInset, top = 20.dp, end = 18.dp, bottom = 20.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 64.dp),
            ) {
                Text(
                    text = stringResource(R.string.high_performance_mode),
                    style = CardLabelStyle,
                    color = Color.White.copy(alpha = 0.9f),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (highPerformanceMode) {
                        stringResource(R.string.high_performance_active, selectedPerformanceRefreshRate)
                    } else {
                        stringResource(R.string.high_performance_subtitle)
                    },
                    style = CaptionStyle.copy(fontSize = 11.sp, lineHeight = 15.sp),
                    color = Color.White.copy(alpha = 0.6f),
                )
            }
            AppSwitch(
                checked = highPerformanceMode,
                onCheckedChange = { enabled ->
                    if (enabled) showWarning = true else onHighPerformanceMode(false)
                },
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }

        if (highPerformanceMode) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(LabColors.Card)
                    .padding(horizontal = CardTextInset, vertical = 18.dp),
            ) {
                Text(
                    text = stringResource(R.string.refresh_rate),
                    style = CardLabelStyle,
                    color = Color.White.copy(alpha = 0.9f),
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    supportedRefreshRates.forEach { rate ->
                        val selected = rate == selectedPerformanceRefreshRate
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RefreshRatePillShape)
                                .background(if (selected) Color.White else LabColors.Row)
                                .clickable(remember { MutableInteractionSource() }, null) {
                                    onPerformanceRefreshRate(rate)
                                }
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = "$rate Hz",
                                style = CaptionStyle.copy(fontSize = 12.sp),
                                color = if (selected) Color.Black else Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showWarning) {
        AlertDialog(
            onDismissRequest = { showWarning = false },
            title = { Text(stringResource(R.string.high_performance_before_enabling)) },
            text = { Text(stringResource(R.string.high_performance_battery_warning)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWarning = false
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        val settingsIntent = intent.takeIf {
                            it.resolveActivity(context.packageManager) != null
                        } ?: Intent(Settings.ACTION_SETTINGS)
                        batterySettingsLauncher.launch(settingsIntent)
                    },
                ) {
                    Text(stringResource(R.string.open_battery_settings))
                }
            },
            dismissButton = {
                TextButton(onClick = { showWarning = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showConfirmation) {
        AlertDialog(
            onDismissRequest = { showConfirmation = false },
            title = { Text(stringResource(R.string.enable_high_performance_title)) },
            text = { Text(stringResource(R.string.enable_high_performance_confirmation)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmation = false
                        onHighPerformanceMode(true)
                        onAnimations(true)
                        onElementBlur(true)
                        onDisableBlur(false)
                        onGlassPerformance(LiquidGlassMode.FULL)
                    },
                ) {
                    Text(stringResource(R.string.enable))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmation = false }) {
                    Text(stringResource(R.string.not_yet))
                }
            },
        )
    }
}
