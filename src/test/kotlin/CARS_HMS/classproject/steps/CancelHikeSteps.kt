package CARS_HMS.classproject.steps

import CARS_HMS.classproject.application.usecases.implementation.CancelHikeImpl
import CARS_HMS.classproject.application.dtos.queries.CancelHikeRequest
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.stubs.*

import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.Then

import org.junit.jupiter.api.Assertions.*
import java.time.LocalDateTime

class CancelHikeSteps {

    private val repository = HikeRepositoryStub()
    private val registrationRepository = RegistrationRepositoryStub()
    private val notificationService =
        CancellationNotificationServiceStub()

    private val eventPublisher = DomainEventPublisherStub()

    private val useCase = CancelHikeImpl(
        repository,
        registrationRepository,
        notificationService,
        eventPublisher
    )

    private val now = LocalDateTime.now()

    private var userId = "organizer-1"
    private var reason = "Bad weather"
    private var rejected = false

    private fun createHike(
        start: LocalDateTime = now.plusDays(7),
        status: HikeStatus = HikeStatus.OPEN
    ) {
        repository.add(
            Hike(
                hikeId = "H1",
                organizerId = "organizer-1",
                trailId = "trail-1",
                title = "Test hike",
                description = "Test description",
                capacity = 10,
                schedule = HikeSchedule(
                    startDateTime = start,
                    durationMinutes = 120,
                    registrationDeadline = start.minusDays(1)
                ),
                status = status
            )
        )
    }

    private fun cancelHike() {
        val previousStatus = repository.findById("H1")!!.status

        try {
            useCase.cancelHike(
                CancelHikeRequest(
                    hikeId = "H1",
                    cancelledBy = userId,
                    reason = reason
                )
            )
        } catch (e: IllegalArgumentException) {
            rejected = true
        } catch (e: IllegalStateException) {
            rejected = true
        }

        CancellationSteps.recordRejection(rejected)

        if (rejected) {
            assertEquals(
                previousStatus,
                repository.findById("H1")!!.status
            )
            assertTrue(notificationService.notifications.isEmpty())
        }
    }

    @Given("an existing hike has not started")
    fun existingHike() {
        createHike()

        registrationRepository.save(
            Registration(
                registrationId = "R1",
                hikerId = "hiker-1",
                hikeId = "H1",
                registeredAt = now.minusDays(2),
                status = RegistrationStatus.CONFIRMED
            )
        )

        registrationRepository.save(
            Registration(
                registrationId = "R2",
                hikerId = "hiker-2",
                hikeId = "H1",
                registeredAt = now.minusDays(1),
                status = RegistrationStatus.WAITLISTED
            )
        )
    }

    @Given("an authorized organizer is authenticated")
    fun authorizedOrganizer() {
        userId = "organizer-1"
    }

    @When("the organizer cancels the hike with a reason")
    fun organizerCancels() {
        reason = "Bad weather"
        cancelHike()
    }

    @Then("the hike status becomes \"CANCELLED\"")
    fun verifyCancelledHike() {
        assertFalse(rejected)

        assertEquals(
            HikeStatus.CANCELLED,
            repository.findById("H1")!!.status
        )
    }

    @Then("all confirmed registrations are cancelled")
    fun verifyConfirmedCancelled() {
        assertEquals(
            RegistrationStatus.CANCELLED,
            registrationRepository.findById("R1")!!.status
        )
    }

    @Then("all waitlisted registrations are cancelled")
    fun verifyWaitlistedCancelled() {
        assertEquals(
            RegistrationStatus.CANCELLED,
            registrationRepository.findById("R2")!!.status
        )
    }

    @Then("registered hikers are notified by email")
    fun verifyNotifications() {
        assertEquals(
            setOf("hiker-1", "hiker-2"),
            notificationService.notifications
                .map { it.hikerId }.toSet()
        )
    }

    @Then("the cancellation reason is included")
    fun verifyReason() {
        assertEquals(
            reason,
            repository.findById("H1")!!
                .cancellationDetails?.reason
        )

        assertTrue(
            notificationService.notifications.isNotEmpty()
        )

        assertTrue(
            notificationService.notifications.all {
                it.reason == reason
            }
        )
    }

    @Given("a hike has already started")
    fun hikeStarted() {
        createHike(start = now.minusHours(1))
    }

    @When("an authorized user attempts to cancel it")
    fun authorizedCancellation() {
        userId = "organizer-1"
        cancelHike()
    }

    @Given("a hike is already cancelled")
    fun alreadyCancelled() {
        createHike(status = HikeStatus.CANCELLED)
    }

    @Then("the system rejects the duplicate cancellation")
    fun verifyDuplicateRejected() {
        assertTrue(rejected)

        assertEquals(
            HikeStatus.CANCELLED,
            repository.findById("H1")!!.status
        )

        assertTrue(notificationService.notifications.isEmpty())
    }

    @Given("an unauthenticated user")
    fun unauthenticatedUser() {
        userId = ""
        createHike()
    }

    @When("the user attempts to cancel a hike")
    fun userAttemptsCancellation() {
        cancelHike()
    }

    @When("the organizer attempts to cancel without a reason")
    fun cancellationWithoutReason() {
        reason = ""
        cancelHike()
    }
}