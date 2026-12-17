package com.marketplace.backend.repository

import com.marketplace.backend.entity.Listing
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface ListingRepository : JpaRepository<Listing, Long> {
    fun findByUserIdOrderByCreatedAtDesc(userId: Long): List<Listing>

    @Query("SELECT l FROM Listing l WHERE l.listingServer = :server AND l.category = :category ORDER BY l.createdAt DESC")
    fun findByServerAndCategory(@Param("server") server: String, @Param("category") category: String): List<Listing>

    @Query("SELECT l FROM Listing l WHERE l.listingServer IN :servers ORDER BY l.createdAt DESC")
    fun findByServers(@Param("servers") servers: List<String>): List<Listing>

    fun deleteByUserIdAndListingServer(userId: Long, server: String): Long
}
