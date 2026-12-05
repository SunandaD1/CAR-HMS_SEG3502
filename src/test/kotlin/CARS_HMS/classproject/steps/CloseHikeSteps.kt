package CARS_HMS.classproject.steps

import CARS_HMS.classproject.application.usecases.implementation.CloseHikeImpl
import CARS_HMS.classproject.application.dtos.queries.CloseHikesRequest
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.stubs.HikeRepositoryStub
import CARS_HMS.classproject.stubs.RegistrationRepositoryStub
import CARS_HMS.classproject.stubs.DomainEventPublisherStub

import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.Then

import org.junit.jupiter.api.Assertions.*
import java.time.LocalDateTime

class CloseHikeSteps {

    private val repository = HikeRepositoryStub()
    private val registrationRepository = RegistrationRepositoryStub()

    private val eventPublisher = DomainEventPublisherStub()

    private val useCase = CloseHikeImpl(
        repository,
        eventPublisher
    )
    private val now = LocalDateTime.now()

    private fun createHike(
        id: String,
        deadline: LocalDateTime,
        status: HikeStatus = HikeStatus.OPEN
    ): Hike {
        return Hike(
            hikeId = id,
            organizerId = "organizer-1",
            trailId = "trail-1",
            title = "Test hike",
            description = "Test description",
            capacity = 10,
            schedule = HikeSchedule(
                startDateTime = now.plusDays(7),
                durationMinutes = 120,
                registrationDeadline = deadline
            ),
            status = status
        )
    }

    @Given("a hike has reached its registration deadline")
    fun deadlineReached() {
        repository.add(createHike("H1", now))
    }

    @Given("the hike is not cancelled")
    fun hikeNotCancelled() {
        assertNotEquals(
            HikeStatus.CANCELLED,
            repository.findById("H1")!!.status
        )
    }

    @When("the system processes registration deadlines")
    fun processDeadlines() {
        useCase.closeExpiredRegistrations(
            CloseHikesRequest(now)
        )
    }

    @Then("the hike status becomes \"CLOSED\"")
    fun verifyStatus() {
        assertEquals(
            HikeStatus.CLOSED,
            repository.findById("H1")!!.status
        )

        assertTrue(
            eventPublisher.events.any {
                it is HikeClosed && it.hikeId == "H1"
            }
        )
    }

    @Then("new registrations are not accepted")
    fun registrationsNotAccepted() {
        assertEquals(
            HikeStatus.CLOSED,
            repository.findById("H1")!!.status
        )
    }

    @Then("registration cancellations are not accepted")
    fun cancellationsNotAccepted() {
        assertEquals(
            HikeStatus.CLOSED,
            repository.findById("H1")!!.status
        )
    }

    @Given("a hike registration deadline has not been reached")
    fun deadlineNotReached() {
        repository.add(
            createHike("H1", now.plusDays(1))
        )
    }

    @Then("the hike is not closed")
    fun verifyNotClosed() {
        assertEquals(
            HikeStatus.OPEN,
            repository.findById("H1")!!.status
        )
    }

    @Given("a hike is cancelled")
    fun cancelledHike() {
        repository.add(
            createHike(
                "H1",
                now.minusDays(1),
                HikeStatus.CANCELLED
            )
        )
    }

    @Given("its registration deadline has passed")
    fun deadlinePassed() {
        assertTrue(
            repository.findById("H1")!!
                .schedule.registrationDeadline.isBefore(now)
        )
    }

    @Then("the hike remains {string}")
    fun verifyUnchangedStatus(status: String) {
        assertEquals(
            HikeStatus.valueOf(status),
            repository.findById("H1")!!.status
        )
    }

    @Given("multiple active hikes have reached their registration deadlines")
    fun multipleExpiredHikes() {
        repository.add(
            createHike("H1", now.minusDays(1))
        )

        repository.add(
            createHike("H2", now.minusDays(2))
        )

        repository.add(
            createHike("H3", now, HikeStatus.FULL)
        )
    }

    @Then("all eligible hikes are closed")
    fun verifyAllClosed() {
        assertEquals(3, repository.findAll().size)

        assertTrue(
            repository.findAll().all {
                it.status == HikeStatus.CLOSED
            }
        )
    }

    fun waitlistedRegistrations() {
        registrationRepository.save(
            Registration(
                registrationId = "R1",
                hikerId = "hiker-1",
                hikeId = "H1",
                registeredAt = now.minusDays(1),
                status = RegistrationStatus.WAITLISTED
            )
        )
    }

    @Then("the waitlisted registrations remain {string}")
    fun verifyWaitlistedStatus(status: String) {
        val registrations =
            registrationRepository.findByHikeId("H1")

        assertTrue(registrations.isNotEmpty())

        assertTrue(
            registrations.all {
                it.status == RegistrationStatus.valueOf(status)
            }
        )
    }
}