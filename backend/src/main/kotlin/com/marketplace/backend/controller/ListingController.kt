package com.marketplace.backend.controller

import com.marketplace.backend.dto.CreateListingRequest
import com.marketplace.backend.dto.ListingDto
import com.marketplace.backend.service.ListingService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/listings")
class ListingController(private val listingService: ListingService) {

    @PostMapping
    fun createListing(@RequestBody request: CreateListingRequest): ResponseEntity<ListingDto> {
        return try {
            ResponseEntity.ok(listingService.createListing(request))
        } catch (_: Exception) {
            ResponseEntity.badRequest().build()
        }
    }

    @GetMapping("/user/{userId}")
    fun getUserListings(@PathVariable userId: Long): ResponseEntity<List<ListingDto>> {
        return ResponseEntity.ok(listingService.getUserListings(userId))
    }

    @GetMapping("/server")
    fun getServerListings(
        @RequestParam server: String,
        @RequestParam category: String
    ): ResponseEntity<List<ListingDto>> {
        return ResponseEntity.ok(listingService.getServerListings(server, category))
    }

    @PostMapping("/{id}/view")
    fun recordView(
        @PathVariable id: Long,
        @RequestParam userId: Long
    ): ResponseEntity<Map<String, Long>> {
        val viewsCount = listingService.recordView(id, userId)
        return ResponseEntity.ok(mapOf("viewsCount" to viewsCount))
    }

    @DeleteMapping("/{id}")
    fun deleteListing(@PathVariable id: Long): ResponseEntity<Void> {
        listingService.deleteListing(id)
        return ResponseEntity.ok().build()
    }
}
