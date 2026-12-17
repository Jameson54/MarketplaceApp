package com.marketplace.backend.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "listing_views")
class ListingView(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int? = null,

    @Column(name = "listing_id")
    var listingId: Int = 0,

    @Column(name = "user_id")
    var userId: Long = 0,

    @Column(name = "viewed_at")
    var viewedAt: LocalDateTime = LocalDateTime.now()
)
