package com.minlish.app.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minlish.app.ui.theme.*

// ─── Top App Bar ──────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MinLishTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text       = title,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 18.sp,
                color      = TextPrimary
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại",
                        tint = Green700)
                }
            }
        },
        actions = actions,
        colors  = TopAppBarDefaults.topAppBarColors(
            containerColor = White,
            titleContentColor = TextPrimary,
            actionIconContentColor = Green700
        )
    )
}

// ─── Green primary button ─────────────────────────────────────
@Composable
fun GreenButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick  = onClick,
        enabled  = enabled,
        modifier = modifier.height(50.dp),
        shape    = RoundedCornerShape(14.dp),
        colors   = ButtonDefaults.buttonColors(
            containerColor = Green600,
            contentColor   = White,
            disabledContainerColor = Green200,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

// ─── Outline button ───────────────────────────────────────────
@Composable
fun OutlineGreenButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    OutlinedButton(
        onClick  = onClick,
        modifier = modifier.height(50.dp),
        shape    = RoundedCornerShape(14.dp),
        border   = ButtonDefaults.outlinedButtonBorder.copy(),
        colors   = ButtonDefaults.outlinedButtonColors(
            contentColor = Green700
        )
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, fontWeight = FontWeight.Medium, fontSize = 15.sp)
    }
}

// ─── Card Container ───────────────────────────────────────────
@Composable
fun MinLishCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    elevation: Dp = 2.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Card(
        modifier  = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape     = shape,
        colors    = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        content   = content
    )
}

// ─── Stat badge ───────────────────────────────────────────────
@Composable
fun StatBadge(label: String, value: String, color: Color = Green500, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text       = value,
            fontWeight = FontWeight.Bold,
            fontSize   = 22.sp,
            color      = color
        )
        Text(
            text     = label,
            fontSize = 11.sp,
            color    = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

// ─── Empty state ──────────────────────────────────────────────
@Composable
fun EmptyState(
    emoji: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier            = modifier.fillMaxWidth().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = emoji, fontSize = 56.sp)
        Spacer(Modifier.height(16.dp))
        Text(text = title, style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(text = subtitle, color = TextSecondary, fontSize = 14.sp,
            textAlign = TextAlign.Center)
    }
}

// ─── Progress bar ─────────────────────────────────────────────
@Composable
fun MinLishProgressBar(progress: Float, modifier: Modifier = Modifier) {
    LinearProgressIndicator(
        progress  = progress,
        modifier  = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
        color            = Green500,
        trackColor       = Green100
    )
}

// ─── Section Header ───────────────────────────────────────────
@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text     = text,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        style    = MaterialTheme.typography.labelLarge,
        color    = TextSecondary,
        letterSpacing = 1.sp
    )
}

// ─── Rating Button ────────────────────────────────────────────
@Composable
fun RatingButton(
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick  = onClick,
        modifier = modifier.height(48.dp),
        shape    = RoundedCornerShape(12.dp),
        colors   = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}
