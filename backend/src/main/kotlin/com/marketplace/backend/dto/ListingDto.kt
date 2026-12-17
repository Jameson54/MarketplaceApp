package com.marketplace.backend.dto

import java.math.BigDecimal

data class ListingDto(
    val id: Long?,
    val userId: Long?,
    val sellerNickname: String?,
    val title: String?,
    val description: String?,
    val price: BigDecimal?,
    val priceDisplay: String?,
    val category: String?,
    val listingServer: String?,
    val mediaId: String?,
    val mediaType: String?,
    val createdAt: String,
    val viewsCount: Long
)

data class CreateListingRequest(
    val userId: Long,
    val category: String,
    val title: String,
    val description: String,
    val price: BigDecimal,
    val priceDisplay: String,
    val listingServer: String,
    val mediaId: String?,
    val mediaType: String?,
    val showContacts: String
)
