package CARS_HMS.classproject.steps

import io.cucumber.java.Before
import io.cucumber.java.en.Then
import org.junit.jupiter.api.Assertions.assertTrue

class RegistrationRejectionSteps {

    companion object {
        private val rejected = ThreadLocal<Boolean>()

        fun recordRejection(value: Boolean) {
            rejected.set(value)
        }
    }

    @Before
    fun reset() {
        rejected.remove()
    }

    @Then("the registration is rejected")
    fun verifyRejection() {
        assertTrue(rejected.get() == true)
    }
}