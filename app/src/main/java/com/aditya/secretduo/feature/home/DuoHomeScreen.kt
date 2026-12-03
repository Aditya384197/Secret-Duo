package com.aditya.secretduo.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MicNone
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aditya.secretduo.ui.theme.AccentMint
import com.aditya.secretduo.ui.theme.Lavender
import com.aditya.secretduo.ui.theme.Midnight
import com.aditya.secretduo.ui.theme.MidnightCard
import com.aditya.secretduo.ui.theme.SoftPink
import com.aditya.secretduo.ui.theme.TextPrimary
import com.aditya.secretduo.ui.theme.TextSecondary

@Composable
fun DuoHomeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Midnight)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Header()

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "A little world,",
                color = TextPrimary,
                fontSize = 31.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "just for two.",
                color = Lavender,
                fontSize = 31.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Your own place for the words, memories and moments that matter.",
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }

        PrivateSpaceCard()

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "MADE FOR YOUR MOMENTS",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureTile(Modifier.weight(1f), "Messages", "Words & emojis", Icons.Outlined.Sms)
                FeatureTile(Modifier.weight(1f), "Reels", "Share moments", Icons.Outlined.Movie)
                FeatureTile(Modifier.weight(1f), "Voice", "Notes & calls", Icons.Outlined.MicNone)
            }
        }

        SetupNotice()

        Text(
            text = "PRIVATE BY DESIGN  •  BUILT FOR TWO",
            color = TextSecondary.copy(alpha = 0.72f),
            fontSize = 10.sp,
            letterSpacing = 1.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            DuoMark(42.dp)
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    "SECRET DUO",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    "ONLY TWO. ALWAYS.",
                    color = TextSecondary,
                    fontSize = 9.sp,
                    letterSpacing = 1.8.sp
                )
            }
        }
        Surface(color = Color(0xFF1B1D2B), shape = RoundedCornerShape(50)) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(AccentMint))
                Text(
                    "EARLY BUILD",
                    color = TextSecondary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
private fun DuoMark(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val ring = this.size.minDimension * 0.31f
        val stroke = this.size.minDimension * 0.085f
        drawCircle(
            color = Lavender,
            radius = ring,
            center = androidx.compose.ui.geometry.Offset(this.size.width * 0.39f, this.size.height * 0.5f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawCircle(
            color = SoftPink,
            radius = ring,
            center = androidx.compose.ui.geometry.Offset(this.size.width * 0.61f, this.size.height * 0.5f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawCircle(
            color = Color.White,
            radius = stroke * 0.48f,
            center = androidx.compose.ui.geometry.Offset(this.size.width * 0.5f, this.size.height * 0.5f)
        )
    }
}

@Composable
private fun PrivateSpaceCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(238.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF30245E), Color(0xFF211D42), Color(0xFF181A31))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(28.dp))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x66B8A3FF), Color.Transparent),
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.93f, size.height * 0.08f),
                    radius = size.width * 0.70f
                ),
                radius = size.width * 0.70f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.93f, size.height * 0.08f)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = Lavender, modifier = Modifier.size(14.dp))
                Text(
                    "A PRIVATE SPACE",
                    color = Lavender,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(
                    "Closer, even\nfrom miles away.",
                    color = Color.White,
                    fontSize = 25.sp,
                    lineHeight = 31.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Messages, shared reels and voice moments — all in one little world.",
                    color = Color(0xFFD0CBE5),
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MemberDot("1", Lavender)
                MemberDot("2", SoftPink)
                Text(
                    "TWO MEMBERS. ONE SPACE.",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 9.sp,
                    letterSpacing = 1.0.sp
                )
            }
        }
    }
}

@Composable
private fun MemberDot(label: String, tint: Color) {
    Box(
        modifier = Modifier
            .size(27.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.20f))
            .border(1.dp, tint, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FeatureTile(
    modifier: Modifier = Modifier,
    title: String,
    detail: String,
    icon: ImageVector
) {
    Surface(
        modifier = modifier.height(112.dp),
        color = MidnightCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.055f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(29.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Lavender.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Lavender, modifier = Modifier.size(17.dp))
            }
            Text(title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, color = TextSecondary, fontSize = 9.sp, lineHeight = 12.sp)
        }
    }
}

@Composable
private fun SetupNotice() {
    Surface(
        color = Color(0xFF111923),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, AccentMint.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = SoftPink,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    "Your space is being prepared",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "This is the visual foundation. Sign-in, chat and calling will be connected in the next build phases.",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    lineHeight = 15.sp
                )
            }
        }
    }
}
