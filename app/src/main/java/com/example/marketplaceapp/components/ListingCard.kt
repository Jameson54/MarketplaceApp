package com.example.marketplaceapp.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.marketplaceapp.data.model.ListingDto
import com.example.marketplaceapp.data.model.PropertyCategories
import com.example.marketplaceapp.util.PriceFormatter

@Composable
fun ListingCard(
    listing: ListingDto,
    showSeller: Boolean = false,
    showDeleteButton: Boolean = false,
    onDelete: ((Long) -> Unit)? = null
) {
    val category = listing.category.orEmpty()
    val categoryLabel = if (category.isBlank()) {
        "📦 Объявление"
    } else {
        buildString {
            append(PropertyCategories.emoji(category))
            append(' ')
            append(PropertyCategories.label(category))
        }.trim()
    }
    val priceSource = listing.priceDisplay
        ?.takeIf { it.isNotBlank() }
        ?: listing.price?.toString().takeUnless { it.isNullOrBlank() }
        ?: "0"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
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
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (showSeller) {
                    Text(
                        text = "👤 ${listing.sellerNickname ?: "Неизвестно"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Text(
                        text = "👁 ${listing.viewsCount}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    text = "💰 ${PriceFormatter.display(priceSource)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
