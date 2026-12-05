
package CARS_HMS.classproject.steps

import CARS_HMS.classproject.application.dtos.queries.SendHikeRemindersRequest
import CARS_HMS.classproject.application.usecases.implementation.SendHikeReminderImpl
import CARS_HMS.classproject.domain.communication.WeatherForecast
import CARS_HMS.classproject.domain.hikemanagement.*
import CARS_HMS.classproject.domain.registration.*
import CARS_HMS.classproject.domain.trailmanagement.*
import CARS_HMS.classproject.stubs.*
import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.Then
import org.junit.jupiter.api.Assertions.*
import java.time.LocalDateTime
import java.time.MonthDay

class SendHikeReminderSteps {

    private val hikeRepository = HikeRepositoryStub()
    private val registrationRepository = RegistrationRepositoryStub()
    private val hikerRepository = HikerRepositoryStub()
    private val trailRepository = TrailRepositoryStub()

    private val weatherService = WeatherServiceStub()
    private val emailService = EmailServiceStub()
    private val reminderLogger = ReminderLoggerStub()

    private val useCase = SendHikeReminderImpl(
        hikeRepository,
        registrationRepository,
        hikerRepository,
        trailRepository,
        weatherService,
        emailService,
        reminderLogger
    )

    private val now = LocalDateTime.now()
    private val hikeDate = now.plusDays(1)
    private var result = 0

    private fun createHike(
        status: HikeStatus = HikeStatus.OPEN
    ) {
        trailRepository.add(
            Trail(
                trailId = "T1",
                name = "Test Trail",
                startingPoint = "Ottawa",
                difficulty = TrailDifficulty.INTERMEDIATE,
                hikingAllowed = true,
                openingSeason = OpeningSeason(
                    MonthDay.of(1, 1),
                    MonthDay.of(12, 31)
                )
            )
        )

        hikeRepository.save(
            Hike(
                hikeId = "H1",
                organizerId = "organizer-1",
                trailId = "T1",
                title = "Test Hike",
                description = "Group hike",
                capacity = 10,
                schedule = HikeSchedule(
                    hikeDate,
                    120,
                    now.minusDays(1)
                ),
                status = status
            )
        )
    }

    private fun addRegistration(
        id: String,
        status: RegistrationStatus
    ) {
        hikerRepository.save(TestHikers.create(id))

        registrationRepository.save(
            Registration(
                registrationId = "R-$id",
                hikerId = id,
                hikeId = "H1",
                registeredAt = now.minusDays(2),
                status = status
            )
        )
    }

    private fun addConfirmedHikers() {
        addRegistration(
            "hiker-1",
            RegistrationStatus.CONFIRMED
        )

        addRegistration(
            "hiker-2",
            RegistrationStatus.CONFIRMED
        )
    }

    @Given("a hike starts tomorrow and is not cancelled")
    fun hikeTomorrow() {
        createHike()
    }

    @Given("the hike has confirmed registrations")
    fun confirmedRegistrations() {
        addConfirmedHikers()
    }

    @Given("the forecast at the trailhead predicts no rain or snow")
    fun goodWeather() {
        weatherService.forecast =
            WeatherForecast(false, false)
    }

    @Given("the forecast at the trailhead predicts rain or snow")
    fun badWeather() {
        weatherService.forecast =
            WeatherForecast(true, false)
    }

    @Given("the weather service is unavailable")
    fun weatherUnavailable() {
        weatherService.forecast = null
    }

    fun waitlistedRegistrations() {
        addConfirmedHikers()

        addRegistration(
            "hiker-3",
            RegistrationStatus.WAITLISTED
        )
    }

    @Given("a hike starts tomorrow and is cancelled")
    fun cancelledHike() {
        createHike(HikeStatus.CANCELLED)
        addConfirmedHikers()
    }

    @Given("the email to one confirmed hiker fails")
    fun emailFailure() {
        addConfirmedHikers()
        emailService.failingEmails.add(
            "hiker-1@example.com"
        )
    }

    @When("the system sends hike reminders")
    fun sendReminders() {
        result = useCase.sendHikeReminders(
            SendHikeRemindersRequest(now)
        )
    }

    private fun verifyConfirmedRecipients() {
        assertEquals(2, result)

        assertEquals(
            setOf(
                "hiker-1@example.com",
                "hiker-2@example.com"
            ),
            emailService.sentMessages
                .map { it.recipientEmail }
                .toSet()
        )

        assertEquals(2, emailService.sentMessages.size)
    }

    @Then("each confirmed hiker receives an email with the date, start time, trail and starting point")
    fun verifyReminderDetails() {
        verifyConfirmedRecipients()

        for (message in emailService.sentMessages) {
            assertEquals(
                hikeDate.toLocalDate(),
                message.date
            )

            assertEquals(
                hikeDate.toLocalTime(),
                message.startTime
            )

            assertEquals(
                "Test Trail",
                message.trailName
            )

            assertEquals(
                "Ottawa",
                message.startingPoint
            )
        }
    }

    @Then("the email contains no weather warning")
    fun noWeatherWarning() {
        assertTrue(
            emailService.sentMessages.all {
                it.weatherWarning.isNullOrBlank()
            }
        )
    }

    @Then("each confirmed hiker receives a reminder that includes a weather warning")
    fun weatherWarningIncluded() {
        verifyConfirmedRecipients()

        assertTrue(
            emailService.sentMessages.all {
                !it.weatherWarning.isNullOrBlank()
            }
        )
    }

    @Then("each confirmed hiker receives a reminder without a weather warning")
    fun reminderWithoutWeather() {
        verifyConfirmedRecipients()
        noWeatherWarning()
    }

    @Then("waitlisted hikers do not receive a reminder")
    fun noWaitlistedReminders() {
        verifyConfirmedRecipients()

        assertFalse(
            emailService.sentMessages.any {
                it.recipientEmail ==
                    "hiker-3@example.com"
            }
        )
    }

    @Then("no reminder is sent")
    fun noReminder() {
        assertEquals(0, result)
        assertTrue(emailService.sentMessages.isEmpty())
    }

    @Then("the other confirmed hikers still receive their reminder")
    fun otherRemindersSent() {
        assertEquals(1, result)
        assertEquals(1, emailService.sentMessages.size)

        assertEquals(
            "hiker-2@example.com",
            emailService.sentMessages.first().recipientEmail
        )
    }

    @Then("the failure is logged")
    fun failureLogged() {
        assertTrue(
            reminderLogger.failures.contains(
                "hiker-1@example.com"
            )
        )
    }
}
