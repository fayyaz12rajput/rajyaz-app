package com.rajyaz.marketplace.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rajyaz.marketplace.ui.theme.RajyazCharcoal
import com.rajyaz.marketplace.ui.theme.RajyazGold
import com.rajyaz.marketplace.ui.theme.RajyazGoldLight
import com.rajyaz.marketplace.ui.theme.RajyazNavy
import com.rajyaz.marketplace.ui.theme.RajyazWhite

/**
 * The little RAJYAZ boat mascot: a friendly cartoon sailboat with a smiling
 * face, drawn with Canvas. It floats above the form and its speech bubble
 * tells the user what to type in each field.
 */
@Composable
fun BoatMascot(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Speech bubble
        Box(
            modifier = Modifier
                .background(RajyazWhite, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            AnimatedContent(
                targetState = message,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "boatMessage"
            ) { text ->
                Text(
                    text = text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RajyazNavy
                )
            }
        }
        // Little bubble tail
        Box(
            modifier = Modifier
                .size(14.dp)
                .background(RajyazWhite)
        )
        // The boat itself
        Canvas(modifier = Modifier.size(150.dp, 110.dp)) {
            val w = size.width
            val h = size.height
            // Mast
            drawLine(
                color = RajyazNavy,
                start = Offset(w * 0.5f, h * 0.08f),
                end = Offset(w * 0.5f, h * 0.62f),
                strokeWidth = 6f
            )
            // Flag
            val flag = Path().apply {
                moveTo(w * 0.5f, h * 0.08f)
                lineTo(w * 0.68f, h * 0.14f)
                lineTo(w * 0.5f, h * 0.20f)
                close()
            }
            drawPath(flag, RajyazGold)
            // Sail (white with gold edge)
            val sail = Path().apply {
                moveTo(w * 0.5f, h * 0.12f)
                lineTo(w * 0.5f, h * 0.58f)
                lineTo(w * 0.82f, h * 0.58f)
                close()
            }
            drawPath(sail, RajyazWhite)
            drawPath(sail, RajyazGold, style = Stroke(width = 4f))
            // Small sail on the left
            val smallSail = Path().apply {
                moveTo(w * 0.47f, h * 0.22f)
                lineTo(w * 0.47f, h * 0.58f)
                lineTo(w * 0.20f, h * 0.58f)
                close()
            }
            drawPath(smallSail, RajyazGoldLight)
            // Hull
            val hull = Path().apply {
                moveTo(w * 0.12f, h * 0.62f)
                lineTo(w * 0.88f, h * 0.62f)
                lineTo(w * 0.74f, h * 0.84f)
                lineTo(w * 0.26f, h * 0.84f)
                close()
            }
            drawPath(hull, RajyazGold)
            drawPath(hull, RajyazNavy, style = Stroke(width = 4f))
            // White R on the hull
            drawLine(Color.White, Offset(w * 0.44f, h * 0.67f), Offset(w * 0.44f, h * 0.80f), strokeWidth = 5f)
            drawLine(Color.White, Offset(w * 0.44f, h * 0.67f), Offset(w * 0.56f, h * 0.67f), strokeWidth = 5f)
            drawLine(Color.White, Offset(w * 0.56f, h * 0.67f), Offset(w * 0.56f, h * 0.735f), strokeWidth = 5f)
            drawLine(Color.White, Offset(w * 0.44f, h * 0.735f), Offset(w * 0.56f, h * 0.735f), strokeWidth = 5f)
            drawLine(Color.White, Offset(w * 0.52f, h * 0.735f), Offset(w * 0.60f, h * 0.80f), strokeWidth = 5f)
            // Smiling face on the hull (left of the R)
            drawCircle(Color.White, radius = 5f, center = Offset(w * 0.27f, h * 0.70f))
            drawCircle(RajyazNavy, radius = 2.2f, center = Offset(w * 0.27f, h * 0.70f))
            drawCircle(Color.White, radius = 5f, center = Offset(w * 0.35f, h * 0.70f))
            drawCircle(RajyazNavy, radius = 2.2f, center = Offset(w * 0.35f, h * 0.70f))
            // Smile
            val smile = Path().apply {
                moveTo(w * 0.26f, h * 0.76f)
                quadraticBezierTo(w * 0.31f, h * 0.80f, w * 0.36f, h * 0.76f)
            }
            drawPath(smile, RajyazNavy, style = Stroke(width = 3f))
            // Waves
            val wave1 = Path().apply {
                moveTo(w * 0.06f, h * 0.94f)
                quadraticBezierTo(w * 0.22f, h * 0.88f, w * 0.38f, h * 0.94f)
                quadraticBezierTo(w * 0.54f, h * 1.0f, w * 0.70f, h * 0.94f)
                quadraticBezierTo(w * 0.82f, h * 0.90f, w * 0.94f, h * 0.94f)
            }
            drawPath(wave1, RajyazNavy, style = Stroke(width = 4f))
        }
    }
}

/** Small boat used in the chat panel header. */
@Composable
fun SmallBoatIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(44.dp, 34.dp)) {
        val w = size.width
        val h = size.height
        drawLine(RajyazNavy, Offset(w * 0.5f, h * 0.05f), Offset(w * 0.5f, h * 0.60f), strokeWidth = 4f)
        val sail = Path().apply {
            moveTo(w * 0.5f, h * 0.08f)
            lineTo(w * 0.5f, h * 0.56f)
            lineTo(w * 0.84f, h * 0.56f)
            close()
        }
        drawPath(sail, RajyazWhite)
        val hull = Path().apply {
            moveTo(w * 0.10f, h * 0.60f)
            lineTo(w * 0.90f, h * 0.60f)
            lineTo(w * 0.76f, h * 0.86f)
            lineTo(w * 0.24f, h * 0.86f)
            close()
        }
        drawPath(hull, RajyazGold)
        drawCircle(RajyazCharcoal, radius = 2.4f, center = Offset(w * 0.32f, h * 0.70f))
        drawCircle(RajyazCharcoal, radius = 2.4f, center = Offset(w * 0.44f, h * 0.70f))
    }
}
