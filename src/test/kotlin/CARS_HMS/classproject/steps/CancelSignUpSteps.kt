package CARS_HMS.classproject.steps

import CARS_HMS.classproject.application.usecases.implementation.CancelSignUpImpl
import CARS_HMS.classproject.application.dtos.queries.CancelSignUpRequest
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.stubs.*

import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.Then

import org.junit.jupiter.api.Assertions.*
import java.time.LocalDateTime

class CancelSignUpSteps {

    private val hikeRepository = HikeRepositoryStub()
    private val registrationRepository =
        RegistrationRepositoryStub()

    private val notificationService =
        PromotionNotificationServiceStub()

    private val eventPublisher = DomainEventPublisherStub()

    private val useCase = CancelSignUpImpl(
        hikeRepository,
        registrationRepository,
        notificationService,
        eventPublisher
    )

    private val now = LocalDateTime.now()
    private var confirmedCountBefore = 0
    private var rejected = false

    private fun createHike(
        deadline: LocalDateTime = now.plusDays(2)
    ) {
        hikeRepository.save(
            Hike(
                hikeId = "H1",
                organizerId = "organizer-1",
                trailId = "trail-1",
                title = "Test hike",
                description = "Test description",
                capacity = 1,
                schedule = HikeSchedule(
                    startDateTime = now.plusDays(7),
                    durationMinutes = 120,
                    registrationDeadline = deadline
                ),
                status = HikeStatus.FULL
            )
        )
    }

    private fun addRegistration(
        id: String,
        hikerId: String,
        status: RegistrationStatus,
        registeredAt: LocalDateTime = now.minusDays(1)
    ) {
        registrationRepository.save(
            Registration(
                registrationId = id,
                hikerId = hikerId,
                hikeId = "H1",
                registeredAt = registeredAt,
                status = status
            )
        )
    }

    @Given("a hiker has a confirmed registration")
    fun confirmedRegistration() {
        createHike()

        addRegistration(
            "R1",
            "hiker-1",
            RegistrationStatus.CONFIRMED
        )
    }

    @Given("the registration deadline has not passed")
    fun deadlineNotPassed() {
        val hike = hikeRepository.findById("H1")

        if (hike != null) {
            assertTrue(
                hike.schedule.registrationDeadline.isAfter(now)
            )
        }
    }

    @Given("another hiker is first on the waiting list")
    fun waitingListExists() {
        addRegistration(
            "R2",
            "hiker-2",
            RegistrationStatus.WAITLISTED,
            now.minusHours(3)
        )

        addRegistration(
            "R3",
            "hiker-3",
            RegistrationStatus.WAITLISTED,
            now.minusHours(1)
        )
    }

    @Given("the waiting list is empty")
    fun emptyWaitingList() {
        assertNull(
            registrationRepository.findFirstWaitlisted("H1")
        )
    }

    @Given("a hiker has a waitlisted registration")
    fun waitlistedRegistration() {
        createHike()

        addRegistration(
            "R1",
            "hiker-1",
            RegistrationStatus.WAITLISTED
        )

        addRegistration(
            "R2",
            "hiker-2",
            RegistrationStatus.CONFIRMED
        )
    }

    @Given("the registration deadline has passed")
    fun deadlinePassed() {
        createHike(now.minusDays(1))
    }

    @Given("a hiker has an already cancelled registration")
    fun cancelledRegistration() {
        createHike()

        addRegistration(
            "R1",
            "hiker-1",
            RegistrationStatus.CANCELLED
        )
    }

    private fun cancelRegistration() {
        confirmedCountBefore =
            registrationRepository.countConfirmed("H1")

        val previousStatus =
            registrationRepository.findById("R1")!!.status

        try {
            useCase.cancelSignUp(
                CancelSignUpRequest(
                    registrationId = "R1",
                    hikerId = "hiker-1"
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
                registrationRepository.findById("R1")!!.status
            )

            assertTrue(
                notificationService.notifiedHikers.isEmpty()
            )
        }
    }

    @When("the hiker cancels the registration")
    fun hikerCancels() {
        cancelRegistration()
    }

    @When("the hiker attempts to cancel")
    fun hikerAttemptsCancellation() {
        cancelRegistration()
    }

    @When("the hiker attempts to cancel it again")
    fun hikerAttemptsAgain() {
        cancelRegistration()
    }

    @Then("the registration status becomes {string}")
    fun verifyRegistrationStatus(status: String) {
        assertFalse(rejected)

        assertEquals(
            RegistrationStatus.valueOf(status),
            registrationRepository.findById("R1")!!.status
        )
    }

    @Then("the first waitlisted hiker is confirmed")
    fun verifyPromotion() {
        assertEquals(
            RegistrationStatus.CONFIRMED,
            registrationRepository.findById("R2")!!.status
        )

        assertEquals(
            RegistrationStatus.WAITLISTED,
            registrationRepository.findById("R3")!!.status
        )
    }

    @Then("the promoted hiker is notified by email")
    fun verifyNotification() {
        assertEquals(
            listOf("hiker-2"),
            notificationService.notifiedHikers
        )
    }

    @Then("the hike status becomes \"OPEN\"")
    fun verifyHikeReopened() {
        assertEquals(
            HikeStatus.OPEN,
            hikeRepository.findById("H1")!!.status
        )
    }

    @Then("the confirmed participant count remains unchanged")
    fun verifyParticipantCount() {
        assertEquals(
            confirmedCountBefore,
            registrationRepository.countConfirmed("H1")
        )
    }
}