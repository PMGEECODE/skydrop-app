package com.famage.skydrop.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.famage.skydrop.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreenOverlay(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "SplashLoop")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowScale"
    )

    var startLogo by remember { mutableStateOf(false) }
    var startTitle by remember { mutableStateOf(false) }
    var startTagline by remember { mutableStateOf(false) }

    val logoScale by animateFloatAsState(
        targetValue = if (startLogo) 1f else 0.72f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "LogoScale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (startLogo) 1f else 0f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "LogoAlpha"
    )

    val titleAlpha by animateFloatAsState(
        targetValue = if (startTitle) 1f else 0f,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "TitleAlpha"
    )
    val titleOffsetY by animateDpAsState(
        targetValue = if (startTitle) 0.dp else 18.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "TitleOffsetY"
    )
    val titleLetterSpacing by animateFloatAsState(
        targetValue = if (startTitle) 1.5f else 6.5f,
        animationSpec = tween(560, easing = FastOutSlowInEasing),
        label = "TitleLetterSpacing"
    )

    val taglineAlpha by animateFloatAsState(
        targetValue = if (startTagline) 1f else 0f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "TaglineAlpha"
    )

    LaunchedEffect(Unit) {
        startLogo = true
        delay(300)
        startTitle = true
        delay(220)
        startTagline = true
    }

    val brandTextBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFBAE6FD),
                Color(0xFF38BDF8)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B0F19)),
        contentAlignment = Alignment.Center
    ) {
        // Ambient Radial Glow
        Box(
            modifier = Modifier
                .size(320.dp)
                .scale(glowScale)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0EA5E9).copy(alpha = 0.25f),
                            Color(0xFF6366F1).copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.skydrop_logo),
                contentDescription = "Spidy Logo",
                modifier = Modifier
                    .size(104.dp)
                    .scale(logoScale)
                    .alpha(logoAlpha)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Spidy",
                style = TextStyle(
                    brush = brandTextBrush,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = titleLetterSpacing.sp
                ),
                modifier = Modifier
                    .offset(y = titleOffsetY)
                    .alpha(titleAlpha)
            )

            Spacer(modifier = Modifier.height(24.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(130.dp)
                    .height(3.dp)
                    .alpha(taglineAlpha),
                color = Color(0xFF38BDF8),
                trackColor = Color.White.copy(alpha = 0.08f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "FAST, PRIVATE LOCAL FILE DROP",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8),
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
                modifier = Modifier.alpha(taglineAlpha)
            )
        }
    }
}
