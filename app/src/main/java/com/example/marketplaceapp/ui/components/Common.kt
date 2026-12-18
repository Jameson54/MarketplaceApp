package com.example.marketplaceapp.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marketplaceapp.ui.icons.AppIcons
import com.example.marketplaceapp.ui.theme.*

/**
 * Фоновый слой в стиле уличного игрового HUD: глубокий обсидиан,
 * мягкое верхнее золотисто-фиолетовое свечение и тонкая диагональная сетка.
 */
@Composable
fun StreetCanvasBackground(
    modifier: Modifier = Modifier,
    accentGlow: Color = BrandGold
) {
    Canvas(modifier = modifier.background(ObsidianBg)) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentGlow.copy(alpha = 0.14f),
                    AccentViolet.copy(alpha = 0.05f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.85f, 0f),
                radius = size.width * 1.15f
            )
        )
        // Тонкие диагональные линии текстуры в верхней части
        val step = 36.dp.toPx()
        val lineColor = Color.White.copy(alpha = 0.025f)
        val limit = size.height * 0.45f
        var x = -limit
        while (x < size.width + limit) {
            drawLine(
                color = lineColor,
                start = Offset(x, 0f),
                end = Offset(x + limit, limit),
                strokeWidth = 1f
            )
            x += step
        }
    }
}

/**
 * Фирменная эмблема Hassle Market — геометрический золотой щит + бейдж.
 */
@Composable
fun MarketBrandCrest(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier.size(if (compact) 34.dp else 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val shield = Path().apply {
                    moveTo(w * 0.5f, h * 0.04f)
                    lineTo(w * 0.92f, h * 0.22f)
                    lineTo(w * 0.86f, h * 0.72f)
                    lineTo(w * 0.5f, h * 0.96f)
                    lineTo(w * 0.14f, h * 0.72f)
                    lineTo(w * 0.08f, h * 0.22f)
                    close()
                }
                drawPath(
                    path = shield,
                    brush = Brush.linearGradient(
                        colors = listOf(BrandGoldBright, BrandGold, BrandGoldDeep),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )
                drawPath(
                    path = shield,
                    color = Color.White.copy(alpha = 0.35f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            Text(
                text = "HM",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = if (compact) 12.sp else 16.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic
                ),
                color = TextOnGold
            )
        }
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "HASSLE MARKET",
                    style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                if (!compact) {
                    TagPill(
                        text = "HUB",
                        background = StreetCrimson,
                        contentColor = Color.White
                    )
                }
            }
            if (!compact) {
                Text(
                    text = "ИГРОВАЯ ПЛОЩАДКА • 21 СЕРВЕР",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandGold
                )
            }
        }
    }
}

/**
 * Компактный игровой бейдж (кримсон, золото, фиолетовый и т.д.).
 */
@Composable
fun TagPill(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = StreetCrimson,
    contentColor: Color = Color.White,
    icon: ImageVector? = null
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(11.dp),
                tint = contentColor
            )
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.ExtraBold
            ),
            color = contentColor,
            maxLines = 1
        )
    }
}

/**
 * Пульсирующий индикатор статуса сети / активного сервера (как live-счётчик на hassle.online).
 */
@Composable
fun LiveStatusPill(
    text: String,
    isOnline: Boolean = true,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "live-dot")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val dotColor = if (isOnline) OnlineGreen else StreetCrimson
    val bgColor = if (isOnline) OnlineGreenTint else StreetCrimsonTint

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor.copy(alpha = if (isOnline) pulseAlpha else 1f))
        )
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.ExtraBold
            ),
            color = dotColor,
            maxLines = 1
        )
    }
}

/**
 * Двухсекционная Bento-карточка статистики в духе Hassle Online:
 * верхняя тёмная часть с крупной цифрой, нижняя тонированная полоса с подписью.
 */
@Composable
fun GamingStatCard(
    value: String,
    label: String,
    accentColor: Color,
    tintColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CarbonSurface,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    maxLines = 1
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = accentColor
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tintColor)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Фирменная золотая градиентная CTA-кнопка с курсивным uppercase текстом.
 */
@Composable
fun HasslePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = null
) {
    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(BrandGoldBright, BrandGold, BrandGoldDeep))
    } else {
        Brush.horizontalGradient(listOf(CarbonElevated, CarbonElevated))
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(brush)
            .clickable(enabled = enabled && !isLoading, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) BrandGoldBright.copy(alpha = 0.6f) else CarbonBorder
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.2.dp,
                    color = TextOnGold
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (enabled) TextOnGold else TextSecondary
                        )
                    }
                    Text(
                        text = text.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (enabled) TextOnGold else TextSecondary
                    )
                }
            }
        }
    }
}

/**
 * Верхний заголовок экрана в стиле игрового HUD.
 */
@Composable
fun ScreenTopBarTitle(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = BrandGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Карточка секции с нарисованным акцентным подчёркиванием заголовка и тонкой рамкой.
 */
@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color = BrandGold,
    eyebrow: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CarbonSurface,
        border = BorderStroke(1.dp, CarbonBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (!eyebrow.isNullOrBlank()) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = accentColor
                        )
                    }
                }
                Column {
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    // Акцентная полоса-штрих под заголовком
                    Canvas(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .width(36.dp)
                            .height(3.dp)
                    ) {
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(accentColor, accentColor.copy(alpha = 0f))
                            ),
                            start = Offset(0f, size.height / 2f),
                            end = Offset(size.width, size.height / 2f),
                            strokeWidth = size.height,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun InfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color = BrandGold
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = accentColor.copy(alpha = 0.85f)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimary,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StatusMessage(
    message: String,
    isError: Boolean = false,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = if (isError) StreetCrimson else BrandGold
    val bgBrush = Brush.horizontalGradient(
        listOf(
            if (isError) StreetCrimsonTint else BrandGoldTint,
            CarbonSurface
        )
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgBrush),
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TagPill(
                text = if (isError) "ВНИМАНИЕ" else "ОФЛАЙН",
                background = accent,
                contentColor = if (isError) Color.White else TextOnGold,
                icon = if (isError) AppIcons.Alert else AppIcons.WifiOff
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            if (onRetry != null) {
                TextButton(
                    onClick = onRetry,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "ПОВТОР",
                        style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                        color = BrandGold
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = AppIcons.Storefront,
    accentColor: Color = BrandGold
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = accentColor
            )
        }
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            strokeWidth = 2.5.dp,
            color = BrandGold
        )
    }
}

@Composable
fun ServerChip(
    server: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) BrandGoldTint else CarbonElevated
    val borderColor = if (selected) BrandGold else CarbonBorder
    val textColor = if (selected) BrandGoldBright else TextSecondary

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(BrandGold)
                )
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = "$server СЕРВ.",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = textColor,
                maxLines = 1
            )
        }
    }
}
