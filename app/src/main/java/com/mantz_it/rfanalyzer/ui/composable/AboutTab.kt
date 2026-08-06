package com.mantz_it.rfanalyzer.ui.composable

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.mantz_it.rfanalyzer.BuildConfig
import com.mantz_it.rfanalyzer.R
import com.mantz_it.rfanalyzer.ui.AppScreen
import com.mantz_it.rfanalyzer.ui.RFAnalyzerTheme

/**
 * <h1>RF Analyzer - About Tab</h1>
 *
 * Module:      AboutTab.kt
 * Description: A Tab in the Control Drawer. Gives access to the manual and the purchase button.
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


data class AboutTabActions(
    val onAboutClicked: () -> Unit,
    val onManualClicked: () -> Unit,
    val onTutorialClicked: (AppScreen) -> Unit,
    val onBuyFullVersionClicked: () -> Unit
)

@Composable
fun AboutTabComposable(
    appUsageTime: Int,
    isAppUsageTimeUsedUp: Boolean,
    isFullVersion: Boolean,
    isPurchasePending: Boolean,
    appVersion: String,
    appBuildType: String,
    aboutTabActions: AboutTabActions,
) {
    val context = LocalContext.current
    val buttonHeight = 60.dp
    var showTutorialDialog by remember { mutableStateOf(false) }

    ScrollableColumnWithFadingEdge {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .border(2.dp, MaterialTheme.colorScheme.tertiary, shape = MaterialTheme.shapes.medium) // Border
        ) {
            val usageTimeStr = (appUsageTime*1000L).toTimeSpanString()

            if (BuildConfig.IS_FOSS) {
                Text(
                    "开源版本 (FOSS)",
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(all = 10.dp)
                        .align(Alignment.CenterHorizontally)
                )
                FossDonationOptionDialogContent(
                    usageTimeStr = usageTimeStr,
                    postDonationAction = { }, // TODO: show thank you dialog?
                )
            } else {
                if (isFullVersion) {
                    Column {
                        Text(
                            "许可证：完整版",
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(all = 10.dp)
                                .align(Alignment.CenterHorizontally)
                        )
                        Text(
                            "感谢您对本应用开发的贡献 :)",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(start = 32.dp, end = 32.dp, bottom = 10.dp)
                        )
                    }
                } else {
                    Text(
                        "许可证：试用版",
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(all = 6.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                    Column(modifier = Modifier.padding(start = 10.dp)) {
                        Text(
                            "这是本应用的试用版本，旨在让您先体验所有功能，再决定是否购买完整版。\n" +
                                    "您最多可以使用本应用总计60分钟的实际运行时间。"
                        )
                        Text(
                            "已用时间：$usageTimeStr",
                            fontWeight = FontWeight.SemiBold,
                            color = if (isAppUsageTimeUsedUp) Color.Red else Color.Green,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                        Text(
                            "达到限制后，您将通过一次性应用内购买解锁完整版。\n" +
                                    "感谢您的试用！73 DM4NTZ"
                        )
                    }
                    Button(
                        onClick = aboutTabActions.onBuyFullVersionClicked,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 8.dp).fillMaxWidth()
                    ) {
                        if (isPurchasePending) {
                            Text("购买处理中...", modifier = Modifier.padding(end = 10.dp))
                            CircularProgressIndicator(color = Color.White)
                        } else {
                            Text("解锁完整版", modifier = Modifier.padding(end = 10.dp))
                            Icon(Icons.Default.ShoppingCart, "解锁完整版")
                        }
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(onClick = aboutTabActions.onAboutClicked,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .height(buttonHeight)
                    .padding(end = 3.dp)
                    .weight(1f)
            ) { Text("关于应用") }
            Button(onClick = aboutTabActions.onManualClicked,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .height(buttonHeight)
                    .padding(start = 3.dp)
                    .weight(1f)
            ) { Text("手册") }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, "https://www.youtube.com/watch?v=sui54fqbImw".toUri())
                    context.startActivity(intent)
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .weight(1f)
                    .height(buttonHeight)
                    .padding(end = 3.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.youtube),
                    contentDescription = "YouTube频道",
                    modifier = Modifier.size(75.dp)
                )
            }
            Button(onClick = { showTutorialDialog = true },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .height(buttonHeight)
                    .padding(start = 3.dp)
                    .weight(1f)
            ) { Text("教程") }
        }

        Text("RF Analyzer - 版本 $appVersion ($appBuildType)",
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top=16.dp))
        Text("简体中文汉化: lzh173 (BI7KGA)",
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top=4.dp),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    if (showTutorialDialog) {
        AlertDialog(
            onDismissRequest = { showTutorialDialog = false },
            title = { Text("选择教程") },
            text = {
                Column {
                    TextButton(onClick = { showTutorialDialog = false; aboutTabActions.onTutorialClicked(AppScreen.WelcomeScreen) }) { Text("RF Analyzer 快速入门") }
                    TextButton(onClick = { showTutorialDialog = false; aboutTabActions.onTutorialClicked(AppScreen.BookmarksTutorial) }) { Text("书签管理器教程") }
                }
            },
            confirmButton = {}
        )
    }

}

@Preview
@Composable
fun AboutTabPreview() {
    val snackbarHostState = remember { SnackbarHostState() }
    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        RFAnalyzerTheme {
            AboutTabComposable(
                appUsageTime = 60*60+60*3+13,
                isAppUsageTimeUsedUp = false,
                isFullVersion = false,
                isPurchasePending = true,
                appVersion = "2.0test1",
                appBuildType = "debug",
                aboutTabActions = AboutTabActions(
                    onAboutClicked = { },
                    onManualClicked = { },
                    onTutorialClicked = { },
                    onBuyFullVersionClicked = { },
                )
            )
        }
    }
}