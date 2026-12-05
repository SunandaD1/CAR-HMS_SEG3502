package CARS_HMS.classproject.steps

import CARS_HMS.classproject.application.dtos.queries.SignUpForHikeRequest
import CARS_HMS.classproject.application.dtos.responses.RegistrationDto
import CARS_HMS.classproject.application.usecases.implementation.SignUpForHikeImpl
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.domain.trailmanagement.*
import CARS_HMS.classproject.stubs.*

import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.Then

import org.junit.jupiter.api.Assertions.*
import java.time.LocalDateTime
import java.time.MonthDay

class SignUpForHikeSteps {

    private val hikeRepository = HikeRepositoryStub()
    private val registrationRepository =
        RegistrationRepositoryStub()
    private val registrationFactory =
        RegistrationFactoryStub()
    private val trailRepository = TrailRepositoryStub()
    private val hikerRepository = HikerRepositoryStub()

    private val notificationService =
        RegistrationNotificationServiceStub()

    private val eventPublisher =
        DomainEventPublisherStub()

    private val useCase = SignUpForHikeImpl(
        hikeRepository,
        registrationRepository,
        registrationFactory,
        trailRepository,
        hikerRepository,
        notificationService,
        eventPublisher
    )

    private val now = LocalDateTime.now()

    private var result: RegistrationDto? = null
    private var rejected = false

    private fun createHiker(
        membership: MembershipStatus =
            MembershipStatus.ACTIVE
    ) {
        hikerRepository.save(
            TestHikers.create(
                id = "hiker-1",
                skill = SkillLevel.INTERMEDIATE,
                membership = membership
            )
        )
    }

    private fun createHike(
        status: HikeStatus = HikeStatus.OPEN,
        difficulty: TrailDifficulty =
            TrailDifficulty.ADVANCED
    ) {
        trailRepository.add(
            Trail(
                "T1",
                "Test trail",
                "Ottawa",
                difficulty,
                true,
                OpeningSeason(
                    MonthDay.of(1, 1),
                    MonthDay.of(12, 31)
                )
            )
        )

        hikeRepository.save(
            Hike(
                "H1",
                "organizer-1",
                "T1",
                "Test hike",
                "Test description",
                1,
                HikeSchedule(
                    now.plusDays(7),
                    120,
                    now.plusDays(2)
                ),
                status
            )
        )
    }

    @Given("an authenticated hiker has an active membership")
    fun activeHiker() {
        createHiker()
        createHike()
    }

    @Given("the hike accepts registrations")
    fun acceptsRegistrations() {
        assertEquals(
            HikeStatus.OPEN,
            hikeRepository.findById("H1")!!.status
        )
    }

    @Given("the hike difficulty is within one level above the hiker skill")
    fun permittedDifficulty() {
        createHike(difficulty = TrailDifficulty.ADVANCED)
    }

    @Given("the hike has available places")
    fun availablePlaces() {
        assertEquals(
            0,
            registrationRepository.countConfirmed("H1")
        )
    }

    @Given("an eligible authenticated hiker")
    fun eligibleHiker() {
        createHiker()
        createHike()
    }

    @Given("the hike is full")
    fun fullHike() {
        createHike(status = HikeStatus.FULL)

        registrationRepository.save(
            Registration(
                "R1",
                "other-hiker",
                "H1",
                now.minusDays(1),
                RegistrationStatus.CONFIRMED
            )
        )
    }

    @Given("an authenticated hiker has an inactive membership")
    fun inactiveHiker() {
        createHiker(MembershipStatus.EXPIRED)
        createHike()
    }

    @Given("the hike difficulty exceeds the permitted skill level")
    fun excessiveDifficulty() {
        createHike(difficulty = TrailDifficulty.EXPERT)
    }

    @Given("a hike has status {string}")
    fun hikeWithStatus(status: String) {
        createHiker()
        createHike(HikeStatus.valueOf(status))
    }

    @Given("a hiker already has an active registration for a hike")
    fun existingRegistration() {
        createHiker()
        createHike(status = HikeStatus.FULL)

        registrationRepository.save(
            Registration(
                "R1",
                "hiker-1",
                "H1",
                now.minusDays(1),
                RegistrationStatus.CONFIRMED
            )
        )
    }

    private fun signUp() {
        val before =
            registrationRepository.findByHikeId("H1").size

        try {
            result = useCase.signUp(
                SignUpForHikeRequest(
                    hikerId = "hiker-1",
                    hikeId = "H1"
                )
            )
        } catch (e: IllegalArgumentException) {
            rejected = true
        } catch (e: IllegalStateException) {
            rejected = true
        }

        RegistrationRejectionSteps.recordRejection(
            rejected && result == null
        )

        if (rejected) {
            assertEquals(
                before,
                registrationRepository.findByHikeId("H1").size
            )
            assertTrue(
                notificationService.confirmedHikers.isEmpty()
            )
            assertTrue(
                notificationService.waitingListPositions.isEmpty()
            )
        }
    }

    @When("the hiker signs up for the hike")
    fun successfulSignUp() {
        signUp()
    }

    @When("the hiker attempts to sign up")
    fun attemptSignUp() {
        signUp()
    }

    @When("a hiker attempts to sign up")
    fun attemptRegistration() {
        signUp()
    }

    @When("the hiker attempts to register again")
    fun duplicateRegistration() {
        signUp()
    }

    @Then("the registration status is {string}")
    fun verifyStatus(status: String) {
        assertFalse(rejected)
        assertNotNull(result)
        assertEquals(status, result!!.status)

        assertEquals(
            RegistrationStatus.valueOf(status),
            registrationRepository
                .findById(result!!.registrationId)!!.status
        )
    }

    @Then("the hiker receives a confirmation email")
    fun verifyConfirmation() {
        assertEquals(
            listOf("hiker-1"),
            notificationService.confirmedHikers
        )
    }

    @Then("the hiker receives their waiting list position by email")
    fun verifyWaitingListEmail() {
        assertEquals(
            1,
            notificationService.waitingListPositions["hiker-1"]
        )
    }

}