package CARS_HMS.classproject.steps

import CARS_HMS.classproject.application.dtos.queries.CreateHikeRequest
import CARS_HMS.classproject.application.dtos.responses.HikeDto
import CARS_HMS.classproject.application.usecases.implementation.CreateHikeImpl
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.domain.trailmanagement.*
import CARS_HMS.classproject.stubs.*

import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.Then

import org.junit.jupiter.api.Assertions.*
import java.time.LocalDateTime
import java.time.MonthDay

class CreateHikeSteps {

    private val hikeRepository = HikeRepositoryStub()
    private val hikeFactory = HikeFactoryStub()
    private val trailRepository = TrailRepositoryStub()
    private val hikerRepository = HikerRepositoryStub()
    private val trailService = TrailDataServiceStub()
    private val eventPublisher = DomainEventPublisherStub()

    private val useCase = CreateHikeImpl(
        hikeRepository,
        hikeFactory,
        trailRepository,
        hikerRepository,
        trailService,
        eventPublisher
    )

    private val hikeDate = LocalDateTime.now().plusDays(30)

    private var organizerId = ""
    private var deadline = hikeDate.minusDays(7)
    private var result: HikeDto? = null
    private var rejected = false

    private fun createOrganizer(
        level: SkillLevel = SkillLevel.ADVANCED,
        expired: Boolean = false
    ) {
        organizerId = "organizer-1"

        val certification = Certification(
            "CERT-1",
            hikeDate.toLocalDate().minusYears(1),
            if (expired)
                hikeDate.toLocalDate().minusDays(1)
            else
                hikeDate.toLocalDate().plusYears(1),
            level
        )

        hikerRepository.save(
            TestHikers.create(
                id = organizerId,
                skill = level,
                certification = certification
            )
        )
    }

    private fun createTrail(
        allowed: Boolean = true,
        open: Boolean = true
    ) {
        val excludedDate =
            MonthDay.from(hikeDate.plusMonths(1))

        val season = if (open) {
            OpeningSeason(
                MonthDay.of(1, 1),
                MonthDay.of(12, 31)
            )
        } else {
            OpeningSeason(excludedDate, excludedDate)
        }

        val trail = Trail(
            "T1",
            "Test trail",
            "Ottawa",
            TrailDifficulty.INTERMEDIATE,
            allowed,
            season
        )

        trailRepository.add(trail)
        trailService.clear()
        trailService.add(trail)
    }

    @Given("an authenticated hiking organizer")
    fun authenticatedOrganizer() {
        createOrganizer()
        createTrail()
    }

    @Given("the organizer has a valid certification")
    fun validCertification() {
        createOrganizer()
    }

    @Given("the organizer level meets the trail difficulty")
    fun sufficientLevel() {
        createOrganizer(SkillLevel.ADVANCED)
    }

    @Given("the trail permits hiking")
    fun hikingPermitted() {
        createTrail()
    }

    @Given("the hike date is within the trail opening season")
    fun withinOpeningSeason() {
        createTrail()
    }

    @Given("the registration deadline is valid")
    fun validDeadline() {
        deadline = hikeDate.minusDays(7)
    }

    @Given("the trail is outside its opening season")
    fun trailClosed() {
        createTrail(open = false)
    }

    @Given("the registration deadline is more than 14 days before the hike")
    fun invalidDeadline() {
        deadline = hikeDate.minusDays(15)
    }

    @Given("the organizer certification is invalid on the hike date")
    fun expiredCertification() {
        createOrganizer(expired = true)
    }

    @Given("the organizer level is below the trail difficulty")
    fun insufficientLevel() {
        createOrganizer(SkillLevel.BEGINNER)
    }

    @Given("the trail does not permit hiking")
    fun hikingNotPermitted() {
        createTrail(allowed = false)
    }

    @Given("the NCC trail service is unavailable")
    fun serviceUnavailable() {
        trailService.available = false
    }

    @Given("the trail exists in the last synchronized trail data")
    fun cachedTrailExists() {
        assertNotNull(trailRepository.findById("T1"))
    }

    private fun createHike() {
        try {
            result = useCase.createHike(
                CreateHikeRequest(
                    organizerId = organizerId,
                    title = "Test hike",
                    description = "A group hike",
                    trailId = "T1",
                    startDateTime = hikeDate,
                    durationMinutes = 120,
                    registrationDeadline = deadline,
                    capacity = 10
                )
            )
        } catch (e: IllegalArgumentException) {
            rejected = true
        } catch (e: IllegalStateException) {
            rejected = true
        }
    }

    @When("the organizer creates a hike with valid information")
    fun createValidHike() {
        createHike()
    }

    @When("the organizer attempts to create a hike")
    fun attemptCreation() {
        createHike()
    }

    @When("the user attempts to create a hike")
    fun unauthenticatedCreation() {
        organizerId = ""
        createTrail()
        createHike()
    }

    @Then("the system assigns a unique hike ID")
    fun verifyId() {
        assertNotNull(result)
        val firstId = result!!.hikeId
        assertTrue(firstId.isNotBlank())
        assertNotNull(hikeRepository.findById(firstId))

        createHike()

        assertNotEquals(firstId, result!!.hikeId)
        assertEquals(2, hikeRepository.findAll().size)
    }

    @Then("the hike status is {string}")
    fun verifyStatus(status: String) {
        assertEquals(status, result!!.status)
        assertEquals(
            HikeStatus.valueOf(status),
            hikeRepository.findById(result!!.hikeId)!!.status
        )
    }

    @Then("the creation is rejected")
    fun verifyRejection() {
        assertTrue(rejected)
        assertTrue(hikeRepository.findAll().isEmpty())
    }

    @Then("the hike is created using the last synchronized trail data")
    fun verifyCachedCreation() {
        assertFalse(rejected)
        assertNotNull(result)
        assertEquals("T1", result!!.trailId)
        assertNotNull(
            hikeRepository.findById(result!!.hikeId)
        )
    }
}