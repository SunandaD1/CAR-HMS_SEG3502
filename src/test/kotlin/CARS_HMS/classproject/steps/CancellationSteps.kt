package CARS_HMS.classproject.steps

import io.cucumber.java.Before
import io.cucumber.java.en.Then
import org.junit.jupiter.api.Assertions.assertTrue

class CancellationSteps {

    companion object {
        private val rejected = ThreadLocal.withInitial { false }

        fun recordRejection(value: Boolean) {
            rejected.set(value)
        }
    }

    @Before
    fun reset() {
        rejected.set(false)
    }

    @Then("the cancellation is rejected")
    fun verifyRejection() {
        assertTrue(rejected.get())
    }
}