package CARS_HMS.classproject.steps

import CARS_HMS.classproject.application.dtos.queries.SendHikeRemindersRequest
import CARS_HMS.classproject.application.usecases.implementation.SendHikeReminderImpl
import CARS_HMS.classproject.domain.communication.*
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.domain.trailmanagement.*
import CARS_HMS.classproject.stubs.*
import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.Then
import org.junit.jupiter.api.Assertions.*
import java.time.*

class SendHikeReminderSteps {

    private val hikes = HikeRepositoryStub()
    private val hikers = HikerRepositoryStub()
    private val trails = TrailRepositoryStub()
    private val registrations = RegistrationRepositoryStub()
    private val weather = WeatherServiceStub()
    private val email = EmailServiceStub()
    private val logger = ReminderLoggerStub()
    private val factory = HikerFactoryStub()

    private val communication = CommunicationFacade(
        weather, email, logger
    )

    private val useCase = SendHikeReminderImpl(
        registrations, hikes, hikers, trails, communication
    )

    private val now = LocalDateTime.of(2026, 12, 4, 9, 0)
    private val start = now.plusDays(1)
    private val confirmedEmails = mutableListOf<String>()
    private val waitlistedEmails = mutableListOf<String>()
    private var failedEmail = ""
    private var result = 0

    private fun createHike(status: HikeStatus) {
        trails.add(
            Trail(
                "T1", "Forest Trail", "Main Entrance",
                TrailDifficulty.BEGINNER, true,
                OpeningSeason(
                    MonthDay.of(1, 1),
                    MonthDay.of(12, 31)
                )
            )
        )

        hikes.save(
            Hike(
                "H1", "O1", "T1",
                "Forest Hike", "A group hike", 10,
                HikeSchedule(start, 120, now.minusDays(1)),
                status
            )
        )
    }

    private fun addHiker(
        address: String,
        status: RegistrationStatus
    ) {
        val hiker = factory.create(
            address,
            "Test",
            "Hiker",
            "6135550100",
            "Ottawa",
            LocalDate.of(2000, 1, 1),
            EmergencyContact("Contact", "6135550101"),
            SkillLevel.BEGINNER,
            LiabilityWaiver(true)
        )

        hikers.save(hiker)

        registrations.save(
            Registration(
                "R-" + hiker.hikerId,
                hiker.hikerId,
                "H1",
                now.minusDays(2),
                status
            )
        )

        if (status == RegistrationStatus.CONFIRMED) {
            confirmedEmails.add(address)
        } else {
            waitlistedEmails.add(address)
        }
    }

    @Given("a hike starts tomorrow and is not cancelled")
    fun activeHike() {
        createHike(HikeStatus.OPEN)
    }

    @Given("the hike has confirmed registrations")
    fun confirmedRegistrations() {
        addHiker("first@example.com", RegistrationStatus.CONFIRMED)
        addHiker("second@example.com", RegistrationStatus.CONFIRMED)
    }

    @Given("the forecast at the trailhead predicts no rain or snow")
    fun clearWeather() {
        weather.forecast = WeatherForecast(false, false)
    }

    @Given("the forecast at the trailhead predicts rain or snow")
    fun badWeather() {
        weather.forecast = WeatherForecast(true, false)
    }

    @Given("the weather service is unavailable")
    fun unavailableWeather() {
        weather.forecast = null
    }

    @Given("the hike has waitlisted registrations")
    fun waitlistedRegistrations() {
        confirmedRegistrations()
        addHiker("waiting@example.com", RegistrationStatus.WAITLISTED)
    }

    @Given("a hike starts tomorrow and is cancelled")
    fun cancelledHike() {
        createHike(HikeStatus.CANCELLED)
        confirmedRegistrations()
    }

    @Given("the email to one confirmed hiker fails")
    fun emailFailure() {
        confirmedRegistrations()
        failedEmail = confirmedEmails.first()
        email.failingEmails.add(failedEmail)
    }

    @When("the system sends hike reminders")
    fun sendReminders() {
        result = useCase.sendHikeReminders(
            SendHikeRemindersRequest(now)
        )
    }

    private fun verifyRecipients() {
        assertEquals(
            confirmedEmails.sorted(),
            email.sentMessages.map { it.recipientEmail }.sorted()
        )
        assertEquals(confirmedEmails.size, result)
    }

    @Then("each confirmed hiker receives an email with the date, start time, trail and starting point")
    fun verifyReminderDetails() {
        verifyRecipients()

        email.sentMessages.forEach {
            assertEquals(start.toLocalDate(), it.date)
            assertEquals(start.toLocalTime(), it.startTime)
            assertEquals("Forest Trail", it.trailName)
            assertEquals("Main Entrance", it.startingPoint)
        }
    }

    @Then("the email contains no weather warning")
    fun noWarning() {
        assertTrue(email.sentMessages.all {
            it.weatherWarning == null
        })
    }

    @Then("each confirmed hiker receives a reminder that includes a weather warning")
    fun warningIncluded() {
        verifyRecipients()
        assertTrue(email.sentMessages.all {
            !it.weatherWarning.isNullOrBlank()
        })
    }

    @Then("each confirmed hiker receives a reminder without a weather warning")
    fun reminderWithoutWarning() {
        verifyRecipients()
        noWarning()
    }

    @Then("waitlisted hikers do not receive a reminder")
    fun excludeWaitlisted() {
        verifyRecipients()
        assertTrue(email.sentMessages.none {
            it.recipientEmail in waitlistedEmails
        })
    }

    @Then("no reminder is sent")
    fun noReminder() {
        assertTrue(email.sentMessages.isEmpty())
        assertEquals(0, result)
    }

    @Then("the other confirmed hikers still receive their reminder")
    fun otherRemindersSent() {
        val expected = confirmedEmails.filter {
            it != failedEmail
        }

        assertEquals(
            expected.sorted(),
            email.sentMessages.map { it.recipientEmail }.sorted()
        )
        assertEquals(expected.size, result)
    }

    @Then("the failure is logged")
    fun failureLogged() {
        assertTrue(failedEmail in logger.failures)
    }
}
