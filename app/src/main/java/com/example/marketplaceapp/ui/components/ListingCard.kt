package com.example.marketplaceapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.marketplaceapp.data.api.RetrofitClient
import com.example.marketplaceapp.data.model.ListingDto
import com.example.marketplaceapp.data.model.PropertyCategories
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
    val categoryLabel = if (category.isBlank()) {
        "📦 Объявление"
    } else {
        PropertyCategories.display(category)
    }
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

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (!expanded) {
                    listing.id?.let { id -> onCardClick?.invoke(id) }
                }
                expanded = !expanded
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (mediaUrl != null && listing.mediaType == "photo") {
                AsyncImage(
                    model = mediaUrl,
                    contentDescription = listing.title ?: "Фото объявления",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(8.dp))
            } else if (mediaUrl != null && listing.mediaType == "video") {
                Text(
                    text = "🎬 Прикреплено видео",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = listing.title ?: "Без названия",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                if (showDeleteButton && onDelete != null) {
                    IconButton(
                        onClick = { listing.id?.let { onDelete(it) } }
                    ) {
                        Text("🗑", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Text(
                text = categoryLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = listing.description.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                maxLines = if (expanded) Int.MAX_VALUE else 2
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (showSeller) {
                    Text(
                        text = "👤 ${listing.sellerNickname ?: "Неизвестно"}  •  👁 ${listing.viewsCount}",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Text(
                        text = "👁 ${listing.viewsCount}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    text = "💰 $formattedPrice",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
