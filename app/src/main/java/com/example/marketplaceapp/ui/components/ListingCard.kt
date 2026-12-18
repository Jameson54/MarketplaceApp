package com.example.marketplaceapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.marketplaceapp.data.api.RetrofitClient
import com.example.marketplaceapp.data.model.ListingDto
import com.example.marketplaceapp.data.model.PropertyCategories
import com.example.marketplaceapp.ui.icons.AppIcons
import com.example.marketplaceapp.ui.theme.*
import com.example.marketplaceapp.util.PriceFormatter

@Composable
fun ListingCard(
    listing: ListingDto,
    modifier: Modifier = Modifier,
    showSeller: Boolean = false,
    showDeleteButton: Boolean = false,
    onDelete: ((Long) -> Unit)? = null,
    onCardClick: ((Long) -> Unit)? = null
) {
    var expanded by rememberSaveable(listing.id) { mutableStateOf(false) }

    val category = listing.category.orEmpty()
    val categoryLabel = if (category.isBlank()) "Объявление" else PropertyCategories.label(category)
    val categoryIcon = AppIcons.forCategory(category)
    val accent = categoryAccentColor(category)
    val tint = categoryTintColor(category)
    val formattedPrice = PriceFormatter.formatDisplayOrPrice(
        priceDisplay = listing.priceDisplay,
        price = listing.price
    )
    val mediaUrl = remember(listing.mediaId) {
        listing.mediaId?.takeIf { it.isNotBlank() }?.let { raw ->
            if (raw.startsWith("http://") || raw.startsWith("https://")) raw
            else "${RetrofitClient.BASE_URL}${raw.trimStart('/')}"
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable {
                if (!expanded) {
                    listing.id?.let { id -> onCardClick?.invoke(id) }
                }
                expanded = !expanded
            },
        shape = RoundedCornerShape(16.dp),
        color = CarbonSurface,
        border = BorderStroke(1.dp, CarbonBorder)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // Цветная вертикальная полоса категории по левому краю
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.25f)))
                    )
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp)
            ) {
                if (mediaUrl != null && listing.mediaType == "photo") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = mediaUrl,
                            contentDescription = listing.title ?: "Фото объявления",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        // Тёмный нижний градиент + золотой бейдж цены поверх фото
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                    )
                                )
                        )
                        TagPill(
                            text = formattedPrice,
                            background = BrandGold,
                            contentColor = TextOnGold,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                } else if (mediaUrl != null && listing.mediaType == "video") {
                    TagPill(
                        text = "ВИДЕО ОБЗОР",
                        background = AccentVioletTint,
                        contentColor = AccentViolet,
                        icon = AppIcons.Video
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TagPill(
                            text = categoryLabel,
                            background = tint,
                            contentColor = accent,
                            icon = categoryIcon
                        )
                        if (!listing.listingServer.isNullOrBlank()) {
                            TagPill(
                                text = "${listing.listingServer} СЕРВЕР",
                                background = CarbonElevated,
                                contentColor = TextSecondary
                            )
                        }
                    }

                    if (showDeleteButton && onDelete != null) {
                        IconButton(
                            onClick = { listing.id?.let { onDelete(it) } },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Delete,
                                contentDescription = "Удалить",
                                modifier = Modifier.size(18.dp),
                                tint = StreetCrimson
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = listing.title ?: "Без названия",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = TextPrimary,
                    maxLines = if (expanded) Int.MAX_VALUE else 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (!listing.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = listing.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = if (expanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = CarbonBorderSubtle)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (showSeller) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.Profile,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = BrandGold.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = listing.sellerNickname ?: "Неизвестно",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = TextPrimary
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Eye,
                                contentDescription = "Просмотры",
                                modifier = Modifier.size(14.dp),
                                tint = TextSecondary
                            )
                            Text(
                                text = listing.viewsCount.toString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Text(
                        text = formattedPrice,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic
                        ),
                        color = BrandGold
                    )
                }
            }
        }
    }
}
