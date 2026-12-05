package CARS_HMS.classproject.steps

import CARS_HMS.classproject.application.dtos.queries.*
import CARS_HMS.classproject.application.dtos.responses.HikerDto
import CARS_HMS.classproject.application.usecases.implementation.UpdateHikerImpl
import CARS_HMS.classproject.domain.hikermanagement.*
import CARS_HMS.classproject.stubs.*
import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.Then
import org.junit.jupiter.api.Assertions.*
import java.time.LocalDate

class UpdateHikerSteps {

    private val repository = HikerRepositoryStub()
    private val eventPublisher = DomainEventPublisherStub()

    private val facade = HikerManagementFacade(
        repository,
        InvitationCodeRepositoryStub(),
        HikerFactoryStub(),
        eventPublisher,
        { it == "ADMIN1" }
    )

    private val useCase = UpdateHikerImpl(facade)

    private val hiker = Hiker(
        hikerId = "H1",
        email = "hiker@example.com",
        firstNames = "Test",
        lastName = "Hiker",
        phone = "6135550100",
        address = "Ottawa",
        birthDate = LocalDate.of(2000, 1, 1),
        emergencyContact = EmergencyContact(
            "Emergency Contact", "6135550101"
        ),
        skillLevel = SkillLevel.BEGINNER,
        membershipStatus = MembershipStatus.ACTIVE,
        waiver = LiabilityWaiver(true)
    )

    private var actorId = ""
    private var result: HikerDto? = null
    private var failure: Exception? = null

    init {
        repository.save(hiker)
    }

    @Given("an authenticated hiker")
    fun authenticatedHiker() {
        actorId = hiker.hikerId
    }

    @Given("an authenticated administrator")
    fun authenticatedAdministrator() {
        actorId = "ADMIN1"
    }

    @Given("an authenticated hiker who is not an administrator")
    fun nonAdministrator() {
        actorId = hiker.hikerId
    }

    private fun updateProfile(request: UpdateHikerProfileRequest) {
        try {
            result = useCase.updateHikerProfile(
                request.copy(actorId = actorId)
            )
        } catch (e: Exception) {
            failure = e
        }
    }

    private fun updateAdmin(request: AdminUpdateHikerRequest) {
        try {
            result = useCase.updateHikerByAdministrator(request)
        } catch (e: Exception) {
            failure = e
        }
    }

    @When("the hiker submits a new phone number and address")
    fun updatePersonalInformation() {
        updateProfile(
            UpdateHikerProfileRequest(
                hikerId = actorId,
                phone = "8195550100",
                address = "Gatineau"
            )
        )
    }

    @When("the hiker submits an invalid phone number")
    fun invalidPhone() {
        updateProfile(
            UpdateHikerProfileRequest(
                hikerId = actorId,
                phone = "INVALID"
            )
        )
    }

    @When("the hiker attempts to change the email address")
    fun changeEmail() {
        updateProfile(
            UpdateHikerProfileRequest(
                hikerId = hiker.hikerId,
                email = "newemail@example.com"
            )
        )
    }

    @When("the hiker attempts to update a different hiker")
    fun updateDifferentHiker() {
        repository.save(
            Hiker(
                hikerId = "H2",
                email = "other@example.com",
                firstNames = "Other",
                lastName = "Hiker",
                phone = "6135550200",
                address = "Ottawa",
                birthDate = LocalDate.of(2000, 1, 1),
                emergencyContact = EmergencyContact(
                    "Contact", "6135550201"
                ),
                skillLevel = SkillLevel.BEGINNER,
                membershipStatus = MembershipStatus.ACTIVE,
                waiver = LiabilityWaiver(true)
            )
        )

        updateProfile(
            UpdateHikerProfileRequest(
                hikerId = "H2",
                phone = "8195550100"
            )
        )
    }

    @When("the user attempts to update a hiker")
    fun unauthenticatedUpdate() {
        actorId = ""
        updateProfile(
            UpdateHikerProfileRequest(
                hikerId = hiker.hikerId,
                phone = "8195550100"
            )
        )
    }

    @Then("the hiker information is updated")
    fun informationUpdated() {
        assertNotNull(result)
        val saved = repository.findById(hiker.hikerId)
        assertEquals("8195550100", saved?.phone)
        assertEquals("Gatineau", saved?.address)
    }

    @Then("the hiker information is unchanged")
    fun informationUnchanged() {
        val saved = repository.findById(hiker.hikerId)
        assertEquals("6135550100", saved?.phone)
        assertEquals("Ottawa", saved?.address)
        assertEquals("hiker@example.com", saved?.email)
    }

    @When("the administrator sets the membership status of a hiker to {string}")
    fun changeMembership(status: String) {
        updateAdmin(
            AdminUpdateHikerRequest(
                administratorId = actorId,
                hikerId = hiker.hikerId,
                membershipStatus = status
            )
        )
    }

    @Then("the membership status of the hiker is {string}")
    fun membershipChanged(status: String) {
        assertNotNull(result)
        assertEquals(status, result?.membershipStatus)
        assertEquals(
            status,
            repository.findById(hiker.hikerId)
                ?.membershipStatus?.name
        )
    }

    @When("the administrator records a certificate number, issue date, expiry date and organizer level for a hiker")
    fun recordCertification() {
        updateAdmin(
            AdminUpdateHikerRequest(
                administratorId = actorId,
                hikerId = hiker.hikerId,
                certificateNumber = "CERT001",
                certificationIssueDate = LocalDate.of(2026, 1, 1),
                certificationExpiryDate = LocalDate.of(2028, 1, 1),
                organizerLevel = "ADVANCED"
            )
        )
    }

    @Then("the hiker becomes a hiking organizer")
    fun becomesOrganizer() {
        assertNotNull(result)
        assertTrue(result?.isOrganizer == true)
        assertTrue(
            repository.findById(hiker.hikerId)
                ?.isOrganizer == true
        )
    }

    @Then("the certification and organizer level are recorded")
    fun certificationRecorded() {
        val certification = repository
            .findById(hiker.hikerId)?.certification

        assertNotNull(certification)
        assertEquals(
            "CERT001", certification?.certificateNumber
        )
        assertEquals(
            LocalDate.of(2026, 1, 1),
            certification?.issueDate
        )
        assertEquals(
            LocalDate.of(2028, 1, 1),
            certification?.expiryDate
        )
        assertEquals(
            SkillLevel.ADVANCED,
            certification?.organizerLevel
        )
    }

    @When("the administrator records an expiry date earlier than the issue date")
    fun invalidCertification() {
        updateAdmin(
            AdminUpdateHikerRequest(
                administratorId = actorId,
                hikerId = hiker.hikerId,
                certificateNumber = "CERT002",
                certificationIssueDate = LocalDate.of(2026, 1, 1),
                certificationExpiryDate = LocalDate.of(2025, 1, 1),
                organizerLevel = "ADVANCED"
            )
        )
    }

    @When("the hiker attempts to change their membership status")
    fun unauthorizedMembershipChange() {
        changeMembership("SUSPENDED")
    }

    @When("the administrator updates a hiker that does not exist")
    fun unknownHiker() {
        updateAdmin(
            AdminUpdateHikerRequest(
                administratorId = actorId,
                hikerId = "UNKNOWN",
                membershipStatus = "SUSPENDED"
            )
        )
    }

    @Then("the update is rejected")
    fun updateRejected() {
        assertNotNull(failure)
        assertNull(result)
    }
}


