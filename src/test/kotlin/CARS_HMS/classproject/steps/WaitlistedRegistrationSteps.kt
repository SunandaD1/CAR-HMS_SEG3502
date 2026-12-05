package CARS_HMS.classproject.steps

import io.cucumber.java.Before
import io.cucumber.java.Scenario
import io.cucumber.java.en.Given

class WaitlistedRegistrationSteps(
    private val closeHikeSteps: CloseHikeSteps,
    private val reminderSteps: SendHikeReminderSteps
) {
    private lateinit var scenario: Scenario

    @Before
    fun setup(scenario: Scenario) {
        this.scenario = scenario
    }

    @Given("the hike has waitlisted registrations")
    fun waitlistedRegistrations() {
        when (scenario.name) {
            "Waitlisted hikers are not promoted after closure" ->
                closeHikeSteps.waitlistedRegistrations()

            "Waitlisted hikers do not receive reminders" ->
                reminderSteps.waitlistedRegistrations()

            else -> error("Unexpected scenario")
        }
    }
}