package com.citraproductions.citrapoint.feature.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.citraproductions.citrapoint.core.ui.CitraMark
import com.citraproductions.citrapoint.core.ui.CitraWordmark
import com.citraproductions.citrapoint.core.ui.Navy
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.tr
import kotlinx.coroutines.delay

private const val MinSplashMs = 650L
private const val MaxSplashMs = 1_200L

@Composable
fun SplashScreen(
    loading: Boolean,
    ready: Boolean,
    startedAt: Long,
    onDone: () -> Unit
) {
    val currentOnDone by rememberUpdatedState(onDone)

    LaunchedEffect(loading, ready) {
        val elapsed = android.os.SystemClock.uptimeMillis() - startedAt
        val minRemaining = (MinSplashMs - elapsed).coerceAtLeast(0L)
        if (minRemaining > 0) delay(minRemaining)
        if (!ready) {
            val maxRemaining = (MaxSplashMs - (android.os.SystemClock.uptimeMillis() - startedAt)).coerceAtLeast(0L)
            if (maxRemaining > 0) delay(maxRemaining)
        }
        currentOnDone()
    }

    Box(
        Modifier.fillMaxSize().background(Navy).testTag("splash_screen")
    ) {
        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(160.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                CitraMark(108.dp)
            }
            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "Citra", color = Color.White, fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold, fontSize = 40.sp, letterSpacing = 2.sp
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Point", color = Color(0xFFB9CCFF), fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, fontSize = 26.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Spacer(Modifier.height(28.dp))
            LinearProgressIndicator(
                Modifier.width(104.dp).height(3.dp).clip(RoundedCornerShape(2.dp)),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.24f)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                if (loading) tr("Memuat data...", "Loading data...")
                else tr("Menyiapkan aplikasi...", "Preparing app..."),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
        Column(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Powered by",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.6f)
            )
            Spacer(Modifier.height(4.dp))
            CitraWordmark(
                citraSize = 20.sp,
                subSize = 6.sp,
                citraColor = Color.White,
                subColor = Color(0xFFB9CCFF)
            )
        }
    }
}
