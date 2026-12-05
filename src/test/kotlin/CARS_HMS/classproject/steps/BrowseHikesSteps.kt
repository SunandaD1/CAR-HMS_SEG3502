package CARS_HMS.classproject.steps

import CARS_HMS.classproject.stubs.HikerRepositoryStub
import CARS_HMS.classproject.stubs.TestHikers
import CARS_HMS.classproject.domain.hikermanagement.SkillLevel

import CARS_HMS.classproject.application.usecases.implementation.BrowseHikesImpl
import CARS_HMS.classproject.application.dtos.queries.BrowseHikesRequest
import CARS_HMS.classproject.application.dtos.responses.HikeDto

import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.domain.trailmanagement.*

import CARS_HMS.classproject.stubs.HikeRepositoryStub
import CARS_HMS.classproject.stubs.RegistrationRepositoryStub
import CARS_HMS.classproject.stubs.TrailRepositoryStub

import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.Then

import org.junit.jupiter.api.Assertions.*
import java.time.LocalDateTime
import java.time.MonthDay

class BrowseHikesSteps {

    private val repository = HikeRepositoryStub()
    private val registrationRepository = RegistrationRepositoryStub()
    private val trailRepository = TrailRepositoryStub()
    private val hikerRepository = HikerRepositoryStub()

    private val useCase = BrowseHikesImpl(
        repository,
        registrationRepository,
        trailRepository,
        hikerRepository
    )
    private var results = emptyList<HikeDto>()
    private var requesterId: String? = null

    private fun sampleHike(
        id: String,
        status: String = "OPEN",
        difficulty: String = "MODERATE",
        confirmedCount: Int = 2,
        days: Long = 10
    ): Hike {

        val start = LocalDateTime.now().plusDays(days)

        val trailDifficulty = when (difficulty) {
            "EASY" -> TrailDifficulty.BEGINNER
            "MODERATE" -> TrailDifficulty.INTERMEDIATE
            "DIFFICULT" -> TrailDifficulty.ADVANCED
            else -> TrailDifficulty.EXPERT
        }

        trailRepository.add(
            Trail(
                trailId = "trail-$id",
                name = "Test trail $id",
                startingPoint = "Ottawa",
                difficulty = trailDifficulty,
                hikingAllowed = true,
                openingSeason = OpeningSeason(
                    MonthDay.of(1, 1),
                    MonthDay.of(12, 31)
                )
            )
        )

        repeat(confirmedCount) { i ->
            registrationRepository.save(
                Registration(
                    registrationId = "$id-R$i",
                    hikerId = "hiker-$i",
                    hikeId = id,
                    registeredAt = LocalDateTime.now(),
                    status = RegistrationStatus.CONFIRMED
                )
            )
        }

        return Hike(
            hikeId = id,
            organizerId = "organizer-1",
            trailId = "trail-$id",
            title = "Test hike $id",
            description = "Test hike description",
            capacity = 10,
            schedule = HikeSchedule(
                startDateTime = start,
                durationMinutes = 120,
                registrationDeadline = start.minusDays(1)
            ),
            status = HikeStatus.valueOf(status)
        )
    }

    @Given("there are open hikes in the system")
    fun openHikesExist() {
        repository.add(sampleHike("H1", days = 15))
        repository.add(sampleHike("H2", days = 10))
    }

    @When("a visitor browses available hikes")
    fun visitorBrowses() {
        results = useCase.browseHikes(BrowseHikesRequest())
    }

    @Then("the system displays the open hikes sorted by date")
    fun verifySortedHikes() {
        assertEquals(2, results.size)
        assertTrue(results.all { it.status == "OPEN" })

        assertEquals(
            listOf("H2", "H1"),
            results.map { it.hikeId }
        )
    }

    @Then("each hike shows its trail, difficulty, organizer and remaining places")
    fun verifyHikeDetails() {
        assertTrue(results.isNotEmpty())

        results.forEach {
            assertTrue(it.trailId.isNotBlank())
            assertTrue(it.difficulty.isNotBlank())
            assertTrue(it.organizerId.isNotBlank())
            assertEquals(8, it.capacity - it.confirmedCount)
        }
    }

    @Given("a hike is full and its registration deadline has not passed")
    fun fullHikeExists() {
        repository.add(
            sampleHike(
                "H1",
                "FULL",
                confirmedCount = 10
            )
        )
    }

    @Then("the hike is displayed with {int} remaining places")
    fun verifyRemainingPlaces(expected: Int) {
        assertEquals(1, results.size)

        val hike = results.first()

        assertEquals(
            expected,
            hike.capacity - hike.confirmedCount
        )
    }

    @Given("a hike is closed and another hike is cancelled")
    fun closedAndCancelledHikes() {
        repository.add(sampleHike("H1", "CLOSED"))
        repository.add(sampleHike("H2", "CANCELLED"))
    }

    @Then("neither hike is displayed")
    fun verifyExcludedHikes() {
        assertTrue(results.isEmpty())
    }

    @Given("there are open hikes on several trails, dates and difficulties")
    fun differentHikesExist() {
        repository.add(
            sampleHike("H1", difficulty = "EASY")
        )

        repository.add(
            sampleHike("H2", difficulty = "MODERATE", days = 12)
        )

        repository.add(
            sampleHike("H3", difficulty = "DIFFICULT", days = 15)
        )
    }

    @When("a visitor searches by difficulty {string}")
    fun searchByDifficulty(difficulty: String) {
        results = useCase.browseHikes(
            BrowseHikesRequest(difficulty = difficulty)
        )
    }

    @Then("only hikes with difficulty {string} are displayed")
    fun verifyDifficulty(difficulty: String) {
        assertEquals(1, results.size)
        assertTrue(results.all { it.difficulty == difficulty })
    }

    @Given("an authenticated hiker with skill level {string}")
    fun authenticatedHiker(skillLevel: String) {

        requesterId = "hiker-1"

        val level = when (skillLevel.uppercase()) {
            "EASY", "BEGINNER" -> SkillLevel.BEGINNER
            "MODERATE", "INTERMEDIATE" -> SkillLevel.INTERMEDIATE
            "DIFFICULT", "ADVANCED" -> SkillLevel.ADVANCED
            else -> SkillLevel.EXPERT
        }

        hikerRepository.save(
            TestHikers.create(
                id = "hiker-1",
                skill = level
            )
        )

        repository.add(
            sampleHike("H1", difficulty = "MODERATE")
        )

        repository.add(
            sampleHike("H2", difficulty = "DIFFICULT")
        )
    }

    @When("the hiker browses available hikes")
    fun hikerBrowses() {
        results = useCase.browseHikes(
            BrowseHikesRequest(requesterId = requesterId)
        )
    }

    @Then("the hikes matching the hiker skill level are highlighted")
    fun verifyHighlightedHikes() {
        assertTrue(
            results.any {
                it.hikeId == "H1" && it.matchesSkillLevel
            }
        )

        assertFalse(
            results.any {
                it.hikeId == "H2" && it.matchesSkillLevel
            }
        )
    }

    @Given("there are no open hikes")
    fun noOpenHikes() {
        repository.clear()
        registrationRepository.clear()
        trailRepository.clear()
    }

    @Then("the system displays an empty list")
    fun verifyEmptyList() {
        assertTrue(results.isEmpty())
    }
}