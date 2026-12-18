package com.marketplace.backend.repository

import com.marketplace.backend.entity.ListingView
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ListingViewRepository : JpaRepository<ListingView, Int> {
    fun countByListingId(listingId: Int): Long
    fun existsByListingIdAndUserId(listingId: Int, userId: Long): Boolean
}
