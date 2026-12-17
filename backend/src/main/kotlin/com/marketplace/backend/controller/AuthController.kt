package com.marketplace.backend.controller

import com.marketplace.backend.dto.ChangePasswordRequest
import com.marketplace.backend.dto.LoginRequest
import com.marketplace.backend.dto.RegisterUserRequest
import com.marketplace.backend.dto.AuthResponse
import com.marketplace.backend.service.AuthService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(private val authService: AuthService) {

    @PostMapping("/register")
    fun register(@RequestBody request: RegisterUserRequest): ResponseEntity<AuthResponse> {
        return ResponseEntity.ok(authService.register(request))
    }

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<AuthResponse> {
        return ResponseEntity.ok(authService.login(request))
    }

    @PostMapping("/change-password/{userId}")
    fun changePassword(
        @PathVariable userId: Long,
        @RequestBody request: ChangePasswordRequest
    ): ResponseEntity<AuthResponse> {
        return ResponseEntity.ok(authService.changePassword(userId, request))
    }
}
