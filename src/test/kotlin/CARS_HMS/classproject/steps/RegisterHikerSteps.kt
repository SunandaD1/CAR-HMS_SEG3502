package CARS_HMS.classproject.steps

import CARS_HMS.classproject.application.dtos.queries.RegisterHikerRequest
import CARS_HMS.classproject.application.dtos.responses.HikerDto
import CARS_HMS.classproject.application.usecases.implementation.RegisterHikerImpl
import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.stubs.*
import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.Then
import org.junit.jupiter.api.Assertions.*
import java.time.LocalDate

class RegisterHikerSteps {

    private val repository = HikerRepositoryStub()
    private val invitations = InvitationCodeRepositoryStub()
    private val factory = HikerFactoryStub()
    private val eventPublisher = DomainEventPublisherStub()

    private val facade = HikerManagementFacade(
        repository,
        invitations,
        factory,
        eventPublisher,
        { false }
    )

    private val useCase = RegisterHikerImpl(facade)

    private var request = RegisterHikerRequest(
        invitationCode = "VALID",
        email = "hiker@example.com",
        password = "Password123!",
        firstNames = "Test",
        lastName = "Hiker",
        phone = "6135550100",
        address = "Ottawa",
        birthDate = LocalDate.now().minusYears(25),
        emergencyContactName = "Emergency Contact",
        emergencyContactPhone = "6135550101",
        skillLevel = "BEGINNER",
        waiverAccepted = true
    )

    private var result: HikerDto? = null
    private var failure: Exception? = null

    @Given("a visitor has a valid invitation code")
    fun validInvitation() {
        invitations.save(InvitationCode("VALID"))
    }

    @Given("the email address is not already registered")
    fun unusedEmail() {
        assertNull(repository.findByEmail(request.email))
    }

    @Given("the visitor is 18 years old or older")
    fun adult() {
        request = request.copy(
            birthDate = LocalDate.now().minusYears(25)
        )
    }

    @Given("the visitor is younger than 18 years old")
    fun minor() {
        request = request.copy(
            birthDate = LocalDate.now().minusYears(16)
        )
    }

    @Given("a visitor has an unknown or already used invitation code")
    fun invalidInvitation() {
        request = request.copy(invitationCode = "INVALID")
    }

    @Given("a hiker already exists with the same email address")
    fun existingHiker() {
        validInvitation()
        repository.save(
            factory.create(
                request.email,
                request.firstNames,
                request.lastName,
                request.phone,
                request.address,
                request.birthDate,
                EmergencyContact(
                    request.emergencyContactName,
                    request.emergencyContactPhone
                ),
                SkillLevel.BEGINNER,
                LiabilityWaiver(true)
            )
        )
    }

    @When("the visitor submits complete hiker information and accepts the waiver")
    fun completeRegistration() {
        submitRegistration()
    }

    @When("the visitor submits complete hiker information and the waiver is accepted by a legal guardian named {string}")
    fun guardianRegistration(name: String) {
        request = request.copy(guardianName = name)
        submitRegistration()
    }

    @When("the visitor submits the information without a legal guardian name")
    fun missingGuardian() {
        request = request.copy(guardianName = null)
        submitRegistration()
    }

    @When("the visitor submits the registration")
    fun submitRegistration() {
        try {
            result = useCase.registerHiker(request)
        } catch (e: Exception) {
            failure = e
        }

        RegistrationRejectionSteps.recordRejection(
            failure != null && result == null
        )
    }

    @When("the visitor submits the registration without an emergency contact")
    fun missingEmergencyContact() {
        request = request.copy(
            emergencyContactName = "",
            emergencyContactPhone = ""
        )
        submitRegistration()
    }

    @When("the visitor submits complete information without accepting the waiver")
    fun missingWaiver() {
        request = request.copy(waiverAccepted = false)
        submitRegistration()
    }

    @Then("a hiker is created with the membership status {string}")
    fun membershipStatus(status: String) {
        assertNotNull(result)
        assertEquals(status, result?.membershipStatus)
        assertNotNull(repository.findByEmail(request.email))
    }

    @Then("the hiker skill level is recorded")
    fun skillRecorded() {
        assertEquals(request.skillLevel, result?.skillLevel)
    }

    @Then("the hiker can sign up for hikes")
    fun canSignUp() {
        assertEquals("ACTIVE", result?.membershipStatus)
    }

    @Then("the guardian name is recorded with the waiver")
    fun guardianRecorded() {
        val hiker = repository.findByEmail(request.email)
        assertNotNull(hiker)
        assertEquals(
            request.guardianName,
            hiker?.waiver?.guardianName
        )
    }

}


