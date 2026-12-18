package com.marketplace.backend.service

import com.marketplace.backend.dto.CreateListingRequest
import com.marketplace.backend.dto.ListingDto
import com.marketplace.backend.entity.Listing
import com.marketplace.backend.entity.ListingView
import com.marketplace.backend.repository.ListingRepository
import com.marketplace.backend.repository.ListingViewRepository
import com.marketplace.backend.repository.UserRepository
import org.springframework.stereotype.Service
import java.time.format.DateTimeFormatter

@Service
class ListingService(
    private val listingRepository: ListingRepository,
    private val userRepository: UserRepository,
    private val listingViewRepository: ListingViewRepository
) {

    fun createListing(request: CreateListingRequest): ListingDto {
        val user = userRepository.findById(request.userId).orElse(null)
            ?: throw IllegalArgumentException("User not found")

        val listing = Listing(
            userId = user.userId,
            sellerNickname = user.nickname,
            sellerPhone = user.phone,
            sellerVk = user.vkLink,
            sellerDiscord = user.discord,
            sellerServers = user.servers,
            listingServer = request.listingServer,
            category = request.category,
            title = request.title,
            description = request.description,
            price = request.price,
            priceDisplay = request.priceDisplay,
            mediaId = request.mediaId,
            mediaType = request.mediaType,
            showContacts = request.showContacts
        )
        val saved = listingRepository.save(listing)
        return toDto(saved)
    }

    fun getUserListings(userId: Long): List<ListingDto> {
        return listingRepository.findByUserIdOrderByCreatedAtDesc(userId)
            .map { toDto(it) }
    }

    fun getServerListings(server: String, category: String): List<ListingDto> {
        return listingRepository.findByServerAndCategory(server, category)
            .map { toDto(it) }
    }

    fun deleteListing(id: Long) {
        listingRepository.deleteById(id)
    }

    fun recordView(listingId: Long, userId: Long): Long {
        val listingIdInt = listingId.toInt()
        if (!listingViewRepository.existsByListingIdAndUserId(listingIdInt, userId)) {
            listingViewRepository.save(ListingView(listingId = listingIdInt, userId = userId))
        }
        return listingViewRepository.countByListingId(listingIdInt)
    }

    private fun toDto(listing: Listing): ListingDto {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
        val viewsCount = listing.id?.let { listingViewRepository.countByListingId(it.toInt()) } ?: 0L
        return ListingDto(
            id = listing.id,
            userId = listing.userId,
            sellerNickname = listing.sellerNickname,
            title = listing.title,
            description = listing.description,
            price = listing.price,
            priceDisplay = listing.priceDisplay,
            category = listing.category,
            listingServer = listing.listingServer,
            mediaId = listing.mediaId,
            mediaType = listing.mediaType,
            createdAt = listing.createdAt.format(formatter),
            viewsCount = viewsCount
        )
    }
}
