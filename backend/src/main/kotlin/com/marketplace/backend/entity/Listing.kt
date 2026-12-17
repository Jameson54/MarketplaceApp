package com.marketplace.backend.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "listings")
@Suppress("unused")
class Listing(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "user_id")
    var userId: Long? = null,

    @Column(name = "seller_nickname")
    var sellerNickname: String? = null,

    @Column(name = "seller_phone")
    var sellerPhone: String? = null,

    @Column(name = "seller_vk")
    var sellerVk: String? = null,

    @Column(name = "seller_discord")
    var sellerDiscord: String? = null,

    @Column(name = "seller_servers")
    var sellerServers: String? = null,

    @Column(name = "listing_server")
    var listingServer: String? = null,

    @Column(name = "category")
    var category: String? = null,

    @Column(name = "title")
    var title: String? = null,

    @Column(name = "description", columnDefinition = "TEXT")
    var description: String? = null,

    @Column(name = "price")
    var price: BigDecimal? = null,

    @Column(name = "price_display")
    var priceDisplay: String? = null,

    @Column(name = "media_id", columnDefinition = "TEXT")
    var mediaId: String? = null,

    @Column(name = "media_type")
    var mediaType: String? = null,

    @Column(name = "show_contacts")
    var showContacts: String = "",

    @Column(name = "created_at")
    var createdAt: LocalDateTime = LocalDateTime.now()
)
