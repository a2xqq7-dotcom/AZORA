package com.bluvo.azora.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bluvo.azora.AppConfig
import com.bluvo.azora.R
import com.bluvo.azora.ui.components.AzoraBackground
import com.bluvo.azora.ui.components.AzoraLogo
import com.bluvo.azora.ui.components.RightsFooter
import com.bluvo.azora.ui.theme.Azora
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val c = Azora.colors
    val reveal = remember { Animatable(0f) }
    val textA = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        reveal.animateTo(1f, tween(1000, easing = FastOutSlowInEasing))
        textA.animateTo(1f, tween(500))
        delay(650)
        onDone()
    }
    AzoraBackground {
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AzoraLogo(Modifier.size(150.dp), reveal = { reveal.value })
                Spacer(Modifier.height(22.dp))
                Text(
                    AppConfig.APP_NAME, color = c.text, fontSize = 34.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 10.sp, modifier = Modifier.graphicsLayer { alpha = textA.value }
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.splash_tagline), color = c.textDim, fontSize = 14.sp,
                    modifier = Modifier.graphicsLayer { alpha = textA.value }
                )
            }
            RightsFooter(
                Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 24.dp)
                    .graphicsLayer { alpha = textA.value }
            )
        }
    }
}
