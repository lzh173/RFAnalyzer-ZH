package com.mantz_it.rfanalyzer.ui.composable

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mantz_it.rfanalyzer.LogcatLogger
import androidx.compose.ui.res.painterResource
import com.mantz_it.rfanalyzer.R
import com.mantz_it.rfanalyzer.ui.ColorTheme
import com.mantz_it.rfanalyzer.ui.RFAnalyzerTheme

/**
 * <h1>RF Analyzer - Settings Tab</h1>
 *
 * Module:      SettingsTab.kt
 * Description: A Tab in the Control Drawer. Contains general app settings.
 *
 * @author Dennis Mantz
 *
 * Copyright (C) 2025 Dennis Mantz
 * License: http://www.gnu.org/licenses/gpl.html GPL version 2 or higher
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public
 * License as published by the Free Software Foundation; either
 * version 2 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * General Public License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301 USA
 */


enum class ScreenOrientation(val displayName: String) {
    AUTO("自动"),
    PORTRAIT("竖屏"),
    LANDSCAPE("横屏"),
    REVERSE_PORTRAIT("反向竖屏"),
    REVERSE_LANDSCAPE("反向横屏")
}

enum class FontSize(val displayName: String, val stationLabelFontSize: Float) {
    SMALL("小", 30f),
    NORMAL("中", 40f),
    LARGE("大", 50f)

    ;

    val bandLabelFontSize: Float
        get() = stationLabelFontSize * 0.65f
    val subBandLabelFontSize: Float
        get() = stationLabelFontSize * 0.55f
}

enum class ControlDrawerSide(val displayName: String) {
    RIGHT("右侧"),
    LEFT("左侧"),
}

data class SettingsTabActions(
    val onScreenOrientationChanged: (ScreenOrientation) -> Unit,
    val onFontSizeChanged: (FontSize) -> Unit,
    val onColorThemeChanged: (ColorTheme) -> Unit,
    val onLongPressHelpEnabledChanged: (Boolean) -> Unit,
    val onControlDrawerSideChanged: (ControlDrawerSide) -> Unit,
    val onReverseTuningWheelChanged: (Boolean) -> Unit,
    val onEnableLowPerformanceModeChanged: (Boolean) -> Unit,
    val onLowPerformanceModeFilterQualityChanged: (Float) -> Unit,
    val onRtlsdrAllowOutOfBoundFrequencyChanged: (Boolean) -> Unit,
    val onShowDebugInformationChanged: (Boolean) -> Unit,
    val onLoggingEnabledChanged: (Boolean) -> Unit,
    val onShowLogClicked: () -> Unit,
    val onSaveLogToFileClicked: (Uri) -> Unit,
    val onShareLogClicked: () -> Unit,
    val onDeleteLogClicked: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTabComposable(
    screenOrientation: ScreenOrientation,
    fontSize: FontSize,
    colorTheme: ColorTheme,
    longPressHelpEnabled: Boolean,
    reverseTuningWheel: Boolean,
    controlDrawerSide: ControlDrawerSide,
    enableLowPerformanceMode: Boolean,
    lowPerformanceModeFilterQuality: Float,
    rtlsdrAllowOutOfBoundFrequency: Boolean,
    showDebugInformation: Boolean,
    loggingEnabled: Boolean,
    settingsTabActions: SettingsTabActions
) {
    val destinationFileChooser = rememberCreateFilePicker(
        suggestedFileName = LogcatLogger.logfileName,
        mimeType = "text/plain",
        onAbort = { },
        onFileCreated = { destUri -> settingsTabActions.onSaveLogToFileClicked(destUri) })
    ScrollableColumnWithFadingEdge {
        OutlinedEnumDropDown(
            label = "屏幕方向",
            selectedEnum = screenOrientation,
            enumClass = ScreenOrientation::class,
            getDisplayName = { it.displayName },
            onSelectionChanged = settingsTabActions.onScreenOrientationChanged,
            helpSubPath = "settings.html#screen-orientation"
        )
        OutlinedEnumDropDown(
            label = "应用颜色主题",
            selectedEnum = colorTheme,
            enumClass = ColorTheme::class,
            getDisplayName = { it.displayName },
            onSelectionChanged = settingsTabActions.onColorThemeChanged,
            helpSubPath = "settings.html#app-color-theme"
        )
        OutlinedSteppedSlider(
            label = "字体大小(FFT图)",
            steps = FontSize.entries,
            selectedStepIndex = fontSize.ordinal,
            onSelectedStepIndexChanged = { settingsTabActions.onFontSizeChanged(FontSize.entries[it.toInt()]) },
            formatValue = { value -> value.displayName },
            helpSubPath = "settings.html#font-size-fft-plot"
        )
        OutlinedSwitch(
            label = "上下文帮助系统",
            helpText = "启用后，长按UI元素标签跳转到用户手册",
            isChecked = longPressHelpEnabled,
            onCheckedChange = settingsTabActions.onLongPressHelpEnabledChanged,
            helpSubPath = "settings.html#context-help-system"
        )
        OutlinedSwitch(
            label = "反向调谐轮",
            helpText = "启用此选项后，调谐轮方向将反转。部分用户可能感觉更自然。",
            isChecked = reverseTuningWheel,
            onCheckedChange = settingsTabActions.onReverseTuningWheelChanged,
            helpSubPath = "settings.html#reverse-tuning-wheel"
        )
        OutlinedEnumDropDown(
            label = "控制抽屉对齐(横屏)",
            selectedEnum = controlDrawerSide,
            enumClass = ControlDrawerSide::class,
            getDisplayName = { it.displayName },
            onSelectionChanged = settingsTabActions.onControlDrawerSideChanged,
            helpSubPath = "settings.html#control-drawer-alignment-landscape"
        )
        OutlinedSwitch(
            label = "低性能模式",
            helpText = "此模式降低CPU负载，适用于较旧设备。更改此设置后请重启分析器。然后降低滤波器质量直到音频不再卡顿，但混叠会增加。",
            isChecked = enableLowPerformanceMode,
            onCheckedChange = settingsTabActions.onEnableLowPerformanceModeChanged,
            helpSubPath = "settings.html#low-performance-mode",
        ) {
            Column(modifier = Modifier.padding(horizontal = 15.dp)) {
                Text("信号滤波器质量：")
                OutlinedSlider(
                    label = "",
                    unit = "%",
                    unitInLabel = false,
                    minValue = 1f,
                    maxValue = 99f,
                    decimalPlaces = 0,
                    value = lowPerformanceModeFilterQuality * 100,
                    onValueChanged = { value -> settingsTabActions.onLowPerformanceModeFilterQualityChanged(value/100) },
                    showOutline = false
                )
            }
        }
        OutlinedSwitch(
            label = "允许超范围频率(RTL-SDR)",
            helpText = "允许所有频率值，即使调谐器原本不支持（为RTL-SDR Blog v4启用！）",
            isChecked = rtlsdrAllowOutOfBoundFrequency,
            onCheckedChange = settingsTabActions.onRtlsdrAllowOutOfBoundFrequencyChanged,
            helpSubPath = "settings.html#allow-out-of-bound-frequency-rtl-sdr"
        )
        OutlinedSwitch(
            label = "显示调试信息",
            helpText = "在FFT文本区域显示额外信息",
            isChecked = showDebugInformation,
            onCheckedChange = settingsTabActions.onShowDebugInformationChanged,
            helpSubPath = "settings.html#show-debug-information"
        )
        OutlinedSwitch(
            label = "日志记录",
            helpText = "将应用命令行输出(Logcat)记录到文件",
            isChecked = loggingEnabled,
            onCheckedChange = settingsTabActions.onLoggingEnabledChanged,
            helpSubPath = "settings.html#logging"
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = settingsTabActions.onShowLogClicked,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.padding(end = 3.dp)
                ) {
                    Text("查看日志", modifier = Modifier.padding(horizontal = 6.dp))
                    Icon(
                        painter = painterResource(R.drawable.text_snippet),
                        contentDescription = "查看日志文件"
                    )
                }
                Button(
                    onClick = destinationFileChooser,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.padding(horizontal = 3.dp).weight(1f)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.file_save),
                        contentDescription = "保存日志文件"
                    )
                }
                Button(
                    onClick = settingsTabActions.onShareLogClicked,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.padding(horizontal = 3.dp).weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "分享日志文件"
                    )
                }
                Button(
                    onClick = settingsTabActions.onDeleteLogClicked,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f).padding(start = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "删除日志文件"
                    )
                }
            }
        }
    }
}

@Composable
@Preview
fun SettingsTabPreview() {
    CompositionLocalProvider(LocalShowHelp provides {}) {
        RFAnalyzerTheme {
            SettingsTabComposable(
                screenOrientation = ScreenOrientation.AUTO,
                fontSize = FontSize.NORMAL,
                colorTheme = ColorTheme.RFANALYZER_DARK,
                longPressHelpEnabled = true,
                reverseTuningWheel = false,
                controlDrawerSide = ControlDrawerSide.RIGHT,
                rtlsdrAllowOutOfBoundFrequency = false,
                loggingEnabled = true,
                showDebugInformation = true,
                settingsTabActions = SettingsTabActions(
                    onScreenOrientationChanged = { },
                    onFontSizeChanged = { },
                    onColorThemeChanged = { },
                    onLongPressHelpEnabledChanged = { },
                    onReverseTuningWheelChanged = { },
                    onControlDrawerSideChanged = { },
                    onRtlsdrAllowOutOfBoundFrequencyChanged = { },
                    onShowDebugInformationChanged = { },
                    onLoggingEnabledChanged = { },
                    onShowLogClicked = { },
                    onSaveLogToFileClicked = { },
                    onShareLogClicked = { },
                    onDeleteLogClicked = { },
                    onEnableLowPerformanceModeChanged = {},
                    onLowPerformanceModeFilterQualityChanged = {},
                ),
                enableLowPerformanceMode = true,
                lowPerformanceModeFilterQuality = 0.7f,
            )
        }
    }
}