package com.bluvo.azora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bluvo.azora.AppConfig
import com.bluvo.azora.BuildConfig
import com.bluvo.azora.R
import com.bluvo.azora.ui.components.AzoraLogo
import com.bluvo.azora.ui.components.GlassCard
import com.bluvo.azora.ui.components.RightsFooter
import com.bluvo.azora.ui.components.RoundIconButton
import com.bluvo.azora.ui.components.SectionTitle
import com.bluvo.azora.ui.components.appear
import com.bluvo.azora.ui.theme.Azora

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val c = Azora.colors
    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth().appear(0), verticalAlignment = Alignment.CenterVertically) {
                RoundIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back), onBack)
                Spacer(Modifier.width(14.dp))
                Text(stringResource(R.string.about_title), color = c.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth().appear(1)) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    AzoraLogo(Modifier.size(110.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(AppConfig.APP_NAME, color = c.text, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = 8.sp)
                    Text(stringResource(R.string.about_version, BuildConfig.VERSION_NAME), color = c.textDim, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.about_desc), color = c.text, fontSize = 13.sp, lineHeight = 21.sp)
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth().appear(2)) {
                SectionTitle(stringResource(R.string.about_dev_title))
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(46.dp).clip(CircleShape).background(c.accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) { Text(AppConfig.DEVELOPER_NAME.take(1), color = c.accent, fontWeight = FontWeight.Bold, fontSize = 20.sp) }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(AppConfig.DEVELOPED_BY, color = c.text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(AppConfig.COPYRIGHT, color = c.textDim, fontSize = 12.sp)
                    }
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth().appear(3)) {
                SectionTitle(stringResource(R.string.about_privacy_title))
                Spacer(Modifier.height(10.dp))
                listOf(R.string.about_privacy_1, R.string.about_privacy_2, R.string.about_privacy_3, R.string.about_privacy_4).forEach {
                    Text("•  " + stringResource(it), color = c.text, fontSize = 13.sp, lineHeight = 21.sp, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }
        item { RightsFooter(Modifier.fillMaxWidth().padding(top = 6.dp).navigationBarsPadding()) }
    }
}
