package com.marketplace.backend.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "users")
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    var userId: Long? = null,

    @Column(name = "login", unique = true, nullable = false)
    var login: String = "",

    @Column(name = "nickname")
    var nickname: String? = null,

    @Column(name = "phone")
    var phone: String? = null,

    @Column(name = "vk_link")
    var vkLink: String? = null,

    @Column(name = "discord")
    var discord: String? = null,

    @Column(name = "servers")
    var servers: String = "",

    @Column(name = "password_hash")
    var passwordHash: String? = null,

    @Column(name = "registration_date")
    var registrationDate: LocalDateTime = LocalDateTime.now(),

    @Column(name = "avatar_url")
    var avatarUrl: String? = null,

    @Column(name = "last_profile_update")
    var lastProfileUpdate: LocalDateTime? = null,

    @Column(name = "last_password_change")
    var lastPasswordChange: LocalDateTime? = null
)
