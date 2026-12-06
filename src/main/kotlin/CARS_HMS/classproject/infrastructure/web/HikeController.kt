package CARS_HMS.classproject.infrastructure.web

import CARS_HMS.classproject.application.dtos.queries.*
import CARS_HMS.classproject.application.dtos.responses.HikeDto
import CARS_HMS.classproject.application.usecases.*
import CARS_HMS.classproject.infrastructure.security.AuthenticatedIdentityService
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.time.LocalDateTime

@RestController
@RequestMapping("/api")
class HikeController(
    private val browseHikes: BrowseHikes,
    private val createHike: CreateHike,
    private val cancelHike: CancelHike,
    private val closeHike: CloseHike,
    private val identityService: AuthenticatedIdentityService
) {

    // CU01 - Browse Hikes
    @GetMapping("/hikes")
    fun browse(
        @RequestParam(required = false) trailName: String?,
        @RequestParam(required = false) date: LocalDate?,
        @RequestParam(required = false) difficulty: String?,
        authentication: Authentication?
    ): List<HikeDto> {

        val requesterId = authentication?.let {
            identityService.getUserId(it)
        }

        return browseHikes.browseHikes(
            BrowseHikesRequest(
                requesterId = requesterId,
                trailName = trailName,
                date = date,
                difficulty = difficulty
            )
        )
    }

    // CU02 - Create Hike
    @PostMapping("/organizer/hikes")
    fun create(
        @RequestBody request: CreateHikeRequest,
        authentication: Authentication
    ): HikeDto {

        val organizerId =
            identityService.getUserId(authentication)

        return createHike.createHike(
            request.copy(organizerId = organizerId)
        )
    }

    // CU03 - Cancel Hike
    @PostMapping("/organizer/hikes/{hikeId}/cancel")
    fun cancel(
        @PathVariable hikeId: String,
        @RequestBody request: CancelHikeRequest,
        authentication: Authentication
    ) {
        val organizerId =
            identityService.getUserId(authentication)

        cancelHike.cancelHike(
            request.copy(
                hikeId = hikeId,
                cancelledBy = organizerId
            )
        )
    }

    // CU04 - Manual trigger for demonstration
    @PostMapping("/admin/hikes/close-expired")
    fun closeExpired(): Map<String, Int> {

        val count = closeHike.closeExpiredRegistrations(
            CloseHikesRequest(
                currentTime = LocalDateTime.now()
            )
        )

        return mapOf("closedHikes" to count)
    }
}