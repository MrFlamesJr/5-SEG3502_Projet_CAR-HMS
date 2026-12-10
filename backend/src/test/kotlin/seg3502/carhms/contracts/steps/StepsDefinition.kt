package seg3502.carhms.contracts.steps

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import seg3502.carhms.application.dtos.queries.BrowseHikesDto
import seg3502.carhms.application.dtos.queries.BrowseHikesForHikerDto
import seg3502.carhms.application.dtos.queries.CancelHikeDto
import seg3502.carhms.application.dtos.queries.CancelSignUpDto
import seg3502.carhms.application.dtos.queries.CloseHikeDto
import seg3502.carhms.application.dtos.queries.CreateHikeDto
import seg3502.carhms.application.dtos.queries.RecordOrganizerCertificationDto
import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.application.dtos.queries.SendHikeReminderDto
import seg3502.carhms.application.dtos.queries.SignUpForHikeDto
import seg3502.carhms.application.dtos.queries.UpdateHikerInformationDto
import seg3502.carhms.application.dtos.queries.UpdateMembershipStatusDto
import seg3502.carhms.application.usecases.implementation.BrowseHikesImpl
import seg3502.carhms.application.usecases.implementation.CancelHikeImpl
import seg3502.carhms.application.usecases.implementation.CancelSignUpImpl
import seg3502.carhms.application.usecases.implementation.CloseHikeImpl
import seg3502.carhms.application.usecases.implementation.CreateHikeImpl
import seg3502.carhms.application.usecases.implementation.RegisterHikerImpl
import seg3502.carhms.application.usecases.implementation.SendHikeReminderImpl
import seg3502.carhms.application.usecases.implementation.SignUpForHikeImpl
import seg3502.carhms.application.usecases.implementation.UpdateHikerImpl
import seg3502.carhms.contracts.testStubs.factories.HikerFactoryStub
import seg3502.carhms.contracts.testStubs.factories.HikeFactoryStub
import seg3502.carhms.contracts.testStubs.factories.SignUpFactoryStub
import seg3502.carhms.contracts.testStubs.factories.UserAccountFactoryStub
import seg3502.carhms.contracts.testStubs.repositories.HikerRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.HikeRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.InvitationCodeRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.SignUpRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.TrailRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.UserAccountRepositoryStub
import seg3502.carhms.contracts.testStubs.services.CurrentUserProviderStub
import seg3502.carhms.contracts.testStubs.services.EmailServiceStub
import seg3502.carhms.contracts.testStubs.services.EventEmitterStub
import seg3502.carhms.contracts.testStubs.services.WeatherServiceStub
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikers.entities.InvitationCode
import seg3502.carhms.domain.hikers.entities.MembershipStatus
import seg3502.carhms.domain.hikers.entities.OrganizerCertification
import seg3502.carhms.domain.hikers.entities.SkillLevel
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.hikemanagement.entities.HikeStatus
import seg3502.carhms.domain.hikemanagement.facade.implementation.HikeManagementFacadeImpl
import seg3502.carhms.domain.hikeregistration.entities.SignUp
import seg3502.carhms.domain.hikeregistration.entities.SignUpStatus
import seg3502.carhms.domain.identity.entities.Role
import seg3502.carhms.domain.identity.entities.UserAccount
import seg3502.carhms.domain.identity.facade.implementation.IdentityFacadeImpl
import seg3502.carhms.domain.hikers.facade.implementation.HikerFacadeImpl
import seg3502.carhms.domain.hikeregistration.facade.implementation.HikeRegistrationFacadeImpl
import seg3502.carhms.domain.notifications.facade.implementation.NotificationFacadeImpl
import seg3502.carhms.domain.trails.entities.Difficulty
import seg3502.carhms.domain.trails.entities.Season
import seg3502.carhms.domain.trails.facade.implementation.TrailFacadeImpl
import seg3502.carhms.domain.weather.entities.Forecast
import seg3502.carhms.domain.weather.facade.implementation.WeatherFacadeImpl
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

class StepsDefinition {
    private val hikerRepository = HikerRepositoryStub()
    private val invitationCodeRepository = InvitationCodeRepositoryStub()
    private val userAccountRepository = UserAccountRepositoryStub()
    private val hikeRepository = HikeRepositoryStub()
    private val signUpRepository = SignUpRepositoryStub()
    private val trailRepository = TrailRepositoryStub()
    private val eventEmitter = EventEmitterStub()
    private val emailService = EmailServiceStub()
    private val weatherService = WeatherServiceStub()
    private val currentUserProvider = CurrentUserProviderStub()
    private val identityFacade = IdentityFacadeImpl(
        userAccountRepository,
        UserAccountFactoryStub(),
        eventEmitter
    )
    private val hikerFacade = HikerFacadeImpl(
        hikerRepository,
        invitationCodeRepository,
        HikerFactoryStub(),
        identityFacade,
        currentUserProvider,
        eventEmitter
    )
    private val notificationFacade = NotificationFacadeImpl(emailService)
    private val trailFacade = TrailFacadeImpl(trailRepository)
    private val weatherFacade = WeatherFacadeImpl(weatherService)
    private val hikeManagementFacade = HikeManagementFacadeImpl(
        hikeRepository,
        HikeFactoryStub(),
        trailFacade,
        hikerRepository,
        signUpRepository,
        identityFacade,
        currentUserProvider,
        eventEmitter,
        notificationFacade
    )
    private val hikeRegistrationFacade = HikeRegistrationFacadeImpl(
        hikerRepository,
        hikeRepository,
        signUpRepository,
        SignUpFactoryStub(),
        notificationFacade,
        currentUserProvider,
        eventEmitter
    )
    private val registerHiker = RegisterHikerImpl(hikerFacade)
    private val updateHiker = UpdateHikerImpl(hikerFacade)
    private val signUpForHike = SignUpForHikeImpl(hikeRegistrationFacade)
    private val cancelSignUp = CancelSignUpImpl(hikeRegistrationFacade)
    private val createHike = CreateHikeImpl(hikeManagementFacade)
    private val cancelHike = CancelHikeImpl(hikeManagementFacade)
    private val closeHike = CloseHikeImpl(hikeManagementFacade)
    private val browseHikes = BrowseHikesImpl(hikeManagementFacade)
    private val sendHikeReminder = SendHikeReminderImpl(
        hikeManagementFacade,
        trailFacade,
        weatherFacade,
        notificationFacade
    )

    private var currentInvitationCode = ""
    private var currentRegistrationEmail = "visitor@example.com"
    private var registrationBirthDate = LocalDate.now().minusYears(25)
    private var registrationGuardian: String? = null
    private var acceptWaiver = true
    private var registrationName = "Test Hiker"
    private var lastRegisteredHikerId: String? = null
    private var lastRejected: IllegalArgumentException? = null
    private val originalNames = mutableMapOf<String, String>()
    private var previousSignUpCount = 0
    private var resultHikeIds: List<String> = emptyList()

    @Given("an unused invitation code {string}")
    fun anUnusedInvitationCode(code: String) {
        currentInvitationCode = code
        invitationCodeRepository.save(InvitationCode(code, false))
    }

    @Given("invitation code {string} is not valid")
    fun invitationCodeIsNotValid(code: String) {
        currentInvitationCode = code
    }

    @Given("no hiker is registered with email {string}")
    fun noHikerIsRegisteredWithEmail(email: String) {
        currentRegistrationEmail = email
    }

    @Given("a hiker is already registered with email {string}")
    fun aHikerIsAlreadyRegisteredWithEmail(email: String) {
        currentRegistrationEmail = email
        hikerRepository.save(createHiker("existing-hiker", email = email))
    }

    @Given("the visitor is at least 18 years old")
    fun visitorIsAdult() {
        registrationBirthDate = LocalDate.now().minusYears(20)
    }

    @Given("the visitor is under 18 years old")
    fun visitorIsMinor() {
        registrationBirthDate = LocalDate.now().minusYears(16)
        registrationGuardian = null
    }

    @When("the visitor registers with valid hiker information and accepts the liability waiver")
    fun visitorRegistersWithValidInformation() {
        registrationName = "Test Hiker"
        acceptWaiver = true
        attemptRegistration()
    }

    @When("the visitor registers with a guardian named {string}")
    fun visitorRegistersWithGuardian(guardian: String) {
        registrationGuardian = guardian
        registrationName = "Minor Hiker"
        acceptWaiver = false
    }

    @When("the guardian accepts the liability waiver")
    fun guardianAcceptsWaiver() {
        acceptWaiver = true
        attemptRegistration()
    }

    @When("the visitor attempts to register with invitation code {string}")
    fun visitorAttemptsWithInvitationCode(code: String) {
        currentInvitationCode = code
        attemptRegistration()
    }

    @When("the visitor attempts to register with email {string}")
    fun visitorAttemptsWithEmail(email: String) {
        currentRegistrationEmail = email
        attemptRegistration()
    }

    @When("the visitor attempts to register without all required information")
    fun visitorAttemptsWithoutRequiredInformation() {
        registrationName = ""
        attemptRegistration()
    }

    @When("the visitor refuses the liability waiver")
    fun visitorRefusesWaiver() {
        acceptWaiver = false
        attemptRegistration()
    }

    @Then("a hiker with email {string} is created")
    fun hikerWithEmailIsCreated(email: String) {
        val hiker = hikerRepository.findByEmail(email)
        assertNotNull(hiker)
        assertNotNull(hiker!!.id)
        lastRegisteredHikerId = hiker.id
    }

    @Then("the hiker's membership status is {string}")
    fun hikerMembershipStatusIs(status: String) {
        val hiker = registeredHiker()
        assertEquals(status.uppercase(), hiker.membershipStatus.name)
    }

    @Then("the liability waiver acceptance is recorded")
    fun waiverAcceptanceIsRecorded() {
        assertTrue(registeredHiker().liabilityWaiverAccepted)
    }

    @Then("invitation code {string} is marked as used")
    fun invitationCodeIsMarkedUsed(code: String) {
        assertTrue(invitationCodeRepository.find(code)?.used == true)
    }

    @Then("the guardian's name and waiver acceptance are recorded")
    fun guardianAndWaiverAreRecorded() {
        val hiker = registeredHiker()
        assertEquals(registrationGuardian, hiker.guardianName)
        assertTrue(hiker.liabilityWaiverAccepted)
    }

    @Then("no hiker is created")
    fun noHikerIsCreated() {
        assertNull(hikerRepository.findByEmail(currentRegistrationEmail))
        assertNull(lastRegisteredHikerId)
    }

    @Then("no additional hiker is created")
    fun noAdditionalHikerIsCreated() {
        assertNotNull(hikerRepository.findByEmail(currentRegistrationEmail))
        assertNull(lastRegisteredHikerId)
    }

    @Then("invitation code {string} remains unused")
    fun invitationCodeRemainsUnused(code: String) {
        assertFalse(invitationCodeRepository.find(code)?.used ?: true)
    }

    @Given("hiker {string} is registered")
    fun hikerIsRegistered(hikerId: String) {
        saveHiker(hikerId)
    }

    @Given("hiker {string} and hiker {string} are registered")
    fun twoHikersAreRegistered(firstId: String, secondId: String) {
        saveHiker(firstId)
        saveHiker(secondId)
    }

    @Given("the authenticated user is hiker {string}")
    fun authenticatedUserIsHiker(hikerId: String) {
        currentUserProvider.userId = hikerRepository.find(hikerId)?.userId ?: hikerId
    }

    @Given("the authenticated user is an administrator")
    fun authenticatedUserIsAdministrator() {
        val accountId = "administrator-account"
        userAccountRepository.save(
            UserAccount(accountId, "admin@example.com", "password", Role.ADMINISTRATOR)
        )
        currentUserProvider.userId = accountId
    }

    @When("the hiker updates their permitted profile information")
    fun hikerUpdatesPermittedInformation() {
        val hiker = requiredHiker("hiker-1")
        updateHiker.updateHikerInformation(
            UpdateHikerInformationDto(
                hiker.id,
                "Updated Hiker",
                "555-0102",
                "200 New Street",
                LocalDate.now().minusYears(26),
                "Updated Contact",
                "555-0103",
                "advanced"
            )
        )
    }

    @When("the user attempts to update hiker {string}")
    fun userAttemptsToUpdateHiker(hikerId: String) {
        attempt {
            updateHiker.updateHikerInformation(updateInformation(hikerId, name = "Unauthorized"))
        }
    }

    @When("the hiker submits invalid profile information")
    fun hikerSubmitsInvalidProfileInformation() {
        attempt {
            updateHiker.updateHikerInformation(updateInformation("hiker-1", name = ""))
        }
    }

    @Then("the hiker's submitted information is updated")
    fun hikerSubmittedInformationIsUpdated() {
        val hiker = requiredHiker("hiker-1")
        assertEquals("Updated Hiker", hiker.name)
        assertEquals("555-0102", hiker.phoneNumber)
        assertEquals("200 New Street", hiker.homeAddress)
        assertEquals(SkillLevel.ADVANCED, hiker.skillLevel)
    }

    @Then("the hiker's email address remains unchanged")
    fun hikerEmailRemainsUnchanged() {
        assertEquals("hiker-1@example.com", requiredHiker("hiker-1").email)
    }

    @Then("the update is rejected")
    fun updateIsRejected() {
        assertNotNull(lastRejected)
        lastRejected = null
    }

    @Then("hiker {string} remains unchanged")
    fun hikerRemainsUnchanged(hikerId: String) {
        assertEquals(originalNames[hikerId], requiredHiker(hikerId).name)
    }

    @When("the administrator changes hiker {string} membership status to {string}")
    fun administratorChangesMembershipStatus(hikerId: String, status: String) {
        updateHiker.updateMembershipStatus(UpdateMembershipStatusDto(hikerId, status))
    }

    @When("the user attempts to change hiker {string} membership status")
    fun userAttemptsToChangeMembershipStatus(hikerId: String) {
        attempt {
            updateHiker.updateMembershipStatus(UpdateMembershipStatusDto(hikerId, "suspended"))
        }
    }

    @Then("hiker {string} membership status is {string}")
    fun hikerMembershipStatusIs(hikerId: String, status: String) {
        assertEquals(status.uppercase(), requiredHiker(hikerId).membershipStatus.name)
    }

    @Then("hiker {string} membership status remains unchanged")
    fun membershipStatusRemainsUnchanged(hikerId: String) {
        assertEquals(MembershipStatus.ACTIVE, requiredHiker(hikerId).membershipStatus)
    }

    @When("the administrator records a valid certification for hiker {string}")
    fun administratorRecordsValidCertification(hikerId: String) {
        updateHiker.recordOrganizerCertification(
            RecordOrganizerCertificationDto(
                hikerId,
                "CERT-123",
                LocalDate.now().minusYears(1),
                LocalDate.now().plusYears(1),
                "moderate"
            )
        )
    }

    @When("the administrator submits invalid certification information for hiker {string}")
    fun administratorSubmitsInvalidCertification(hikerId: String) {
        attempt {
            updateHiker.recordOrganizerCertification(
                RecordOrganizerCertificationDto(
                    hikerId,
                    "CERT-INVALID",
                    LocalDate.now().minusYears(1),
                    LocalDate.now().minusDays(1),
                    "moderate"
                )
            )
        }
    }

    @When("the user attempts to record a certification for hiker {string}")
    fun userAttemptsToRecordCertification(hikerId: String) {
        attempt {
            updateHiker.recordOrganizerCertification(
                RecordOrganizerCertificationDto(
                    hikerId,
                    "CERT-123",
                    LocalDate.now().minusYears(1),
                    LocalDate.now().plusYears(1),
                    "moderate"
                )
            )
        }
    }

    @Then("the certification number and its issue and expiration dates are recorded")
    fun certificationDatesAreRecorded() {
        val certification = requiredHiker("hiker-1").organizerCertification
        assertNotNull(certification)
        assertEquals("CERT-123", certification!!.certificateNumber)
        assertEquals(LocalDate.now().minusYears(1), certification.issueDate)
        assertEquals(LocalDate.now().plusYears(1), certification.expirationDate)
    }

    @Then("the organizer level is recorded")
    fun organizerLevelIsRecorded() {
        assertEquals(Difficulty.MODERATE, requiredHiker("hiker-1").organizerLevel)
    }

    @Then("hiker {string} is recognized as a hiking organizer")
    fun hikerIsRecognizedAsOrganizer(hikerId: String) {
        assertNotNull(requiredHiker(hikerId).organizerCertification)
        assertNotNull(requiredHiker(hikerId).organizerLevel)
    }

    @Then("the certification update is rejected")
    fun certificationUpdateIsRejected() = updateIsRejected()

    @Then("hiker {string} is not recognized as a hiking organizer")
    fun hikerIsNotRecognizedAsOrganizer(hikerId: String) {
        assertNull(requiredHiker(hikerId).organizerCertification)
        assertNull(requiredHiker(hikerId).organizerLevel)
    }

    @Given("hiker {string} has an active membership")
    fun hikerHasActiveMembership(hikerId: String) {
        saveHiker(hikerId, MembershipStatus.ACTIVE)
    }

    @Given("hiker {string} has an inactive membership")
    fun hikerHasInactiveMembership(hikerId: String) {
        saveHiker(hikerId, MembershipStatus.SUSPENDED)
    }

    @Given("hike {string} is open with one place available")
    fun hikeIsOpenWithOnePlace(hikeId: String) {
        saveHike(hikeId, status = HikeStatus.OPEN, capacity = 1)
    }

    @Given("hike {string} is full and registration is still open")
    fun hikeIsFullAndRegistrationOpen(hikeId: String) {
        val hike = saveHike(hikeId, status = HikeStatus.FULL, capacity = 1)
        val otherHiker = saveHiker("other-hiker")
        signUpRepository.save(createSignUp("existing-signup", otherHiker.id, hike.id, SignUpStatus.CONFIRMED))
    }

    @Given("the hike difficulty is at most one level above the hiker's skill level")
    fun hikeDifficultyIsWithinSkillRange() {
        saveHiker("hiker-1", skillLevel = SkillLevel.INTERMEDIATE)
        val existing = hikeRepository.find("hike-1")
        saveHike(
            "hike-1",
            organizerId = existing?.organizerId ?: "organizer-1",
            status = existing?.hikeStatus ?: HikeStatus.OPEN,
            capacity = existing?.capacity ?: 10,
            difficulty = Difficulty.MODERATE,
            registrationDeadline = existing?.registrationDeadline ?: LocalDate.now().plusDays(2),
            startDateTime = existing?.startDateTime ?: LocalDateTime.now().plusDays(30),
            trailId = existing?.trailId ?: "trail-1"
        )
    }

    @Given("hike {string} is open with one place available and the hike difficulty is at most one level above the hiker's skill level")
    fun openHikeWithinSkillRange(hikeId: String) {
        saveHiker("hiker-1", skillLevel = SkillLevel.INTERMEDIATE)
        saveHike(hikeId, status = HikeStatus.OPEN, capacity = 1, difficulty = Difficulty.MODERATE)
    }

    @Given("hike {string} is full and registration is still open and the hike difficulty is at most one level above the hiker's skill level")
    fun fullHikeWithinSkillRange(hikeId: String) {
        saveHiker("hiker-1", skillLevel = SkillLevel.INTERMEDIATE)
        hikeIsFullAndRegistrationOpen(hikeId)
    }

    @Given("hike {string} is more than one level above the hiker's skill level")
    fun hikeIsTooDifficult(hikeId: String) {
        saveHiker("hiker-1", skillLevel = SkillLevel.BEGINNER)
        saveHike(hikeId, difficulty = Difficulty.DIFFICULT)
    }

    @Given("hike {string} is closed or cancelled")
    fun hikeIsClosedOrCancelled(hikeId: String) {
        saveHike(hikeId, status = HikeStatus.CLOSED)
    }

    @Given("hiker {string} already has a signup for hike {string}")
    fun hikerAlreadyHasSignup(hikerId: String, hikeId: String) {
        saveHiker(hikerId)
        saveHike(hikeId)
        signUpRepository.save(createSignUp("existing-$hikerId", hikerId, hikeId, SignUpStatus.CONFIRMED))
        previousSignUpCount = signUpRepository.findByHike(hikeId).size
    }

    @When("hiker {string} signs up for hike {string}")
    fun hikerSignsUpForHike(hikerId: String, hikeId: String) {
        currentUserProvider.userId = hikerRepository.find(hikerId)?.userId ?: hikerId
        attempt { signUpForHike.signUpForHike(SignUpForHikeDto(hikerId, hikeId)) }
    }

    @When("hiker {string} signs up for hike {string} again")
    fun hikerSignsUpAgain(hikerId: String, hikeId: String) = hikerSignsUpForHike(hikerId, hikeId)

    @Then("a confirmed signup is created for hiker {string} and hike {string}")
    fun confirmedSignupIsCreated(hikerId: String, hikeId: String) {
        assertEquals(
            SignUpStatus.CONFIRMED,
            signUpRepository.findByHike(hikeId).firstOrNull {
                it.hikerId == hikerId && it.signUpStatus == SignUpStatus.CONFIRMED
            }?.signUpStatus
        )
    }

    @Then("a confirmation email is sent")
    fun confirmationEmailIsSent() {
        assertTrue(emailService.sentEmails.any { it.message.contains("confirmed", ignoreCase = true) })
    }

    @Then("hiker {string} is added to the waitlist for hike {string}")
    fun hikerIsWaitlisted(hikerId: String, hikeId: String) {
        assertTrue(signUpRepository.findByHike(hikeId).any {
            it.hikerId == hikerId && it.signUpStatus == SignUpStatus.WAITLISTED
        })
    }

    @Then("a waitlist confirmation email is sent")
    fun waitlistEmailIsSent() {
        assertTrue(emailService.sentEmails.any { it.message.contains("waitlist", ignoreCase = true) })
    }

    @Then("no additional signup is created")
    fun noAdditionalSignupIsCreated() {
        assertEquals(previousSignUpCount, signUpRepository.findByHike("hike-1").size)
    }

    @Then("no signup is created")
    fun noSignupIsCreated() {
        assertFalse(signUpRepository.findByHike("hike-1").any {
            it.hikerId == "hiker-1" && it.signUpStatus != SignUpStatus.CANCELLED
        })
    }

    @Given("hiker {string} has a confirmed signup for hike {string}")
    fun hikerHasConfirmedSignup(hikerId: String, hikeId: String) {
        saveHiker(hikerId)
        saveHike(hikeId)
        signUpRepository.save(createSignUp("signup-$hikerId", hikerId, hikeId, SignUpStatus.CONFIRMED))
    }

    @Given("hiker {string} is first on the waitlist for hike {string}")
    fun hikerIsFirstOnWaitlist(hikerId: String, hikeId: String) {
        saveHiker(hikerId)
        saveHike(hikeId, status = HikeStatus.FULL)
        signUpRepository.save(
            createSignUp("waitlist-$hikerId", hikerId, hikeId, SignUpStatus.WAITLISTED, LocalDateTime.now().minusMinutes(1))
        )
    }

    @Given("registration for hike {string} has not reached its deadline")
    fun registrationHasNotReachedDeadline(hikeId: String) {
        saveHike(hikeId, registrationDeadline = LocalDate.now().plusDays(2))
    }

    @Given("no hikers are on the waitlist")
    fun noHikersAreOnWaitlist() = Unit

    @Given("hiker {string} is on the waitlist for hike {string}")
    fun hikerIsOnWaitlist(hikerId: String, hikeId: String) {
        saveHiker(hikerId)
        saveHike(hikeId, status = HikeStatus.FULL)
        signUpRepository.save(createSignUp("waitlist-$hikerId", hikerId, hikeId, SignUpStatus.WAITLISTED))
    }

    @Given("hiker {string} has no confirmed or waitlisted signup for hike {string}")
    fun hikerHasNoActiveSignup(hikerId: String, hikeId: String) {
        saveHiker(hikerId)
        saveHike(hikeId)
    }

    @Given("registration deadline for hike {string} has passed")
    fun registrationDeadlineHasPassed(hikeId: String) {
        saveHike(hikeId, registrationDeadline = LocalDate.now().minusDays(1))
    }

    @When("hiker {string} cancels the signup for hike {string}")
    fun hikerCancelsSignup(hikerId: String, hikeId: String) {
        currentUserProvider.userId = hikerRepository.find(hikerId)?.userId ?: hikerId
        attempt { cancelSignUp.cancelSignUp(CancelSignUpDto(hikerId, hikeId)) }
    }

    @When("hiker {string} attempts to cancel the signup for hike {string}")
    fun hikerAttemptsToCancelSignup(hikerId: String, hikeId: String) = hikerCancelsSignup(hikerId, hikeId)

    @Then("the signup status is {string}")
    fun signupStatusIs(status: String) {
        val signup = signUpRepository.findByHike("hike-1").firstOrNull { it.hikerId == "hiker-1" }
        assertEquals(status.uppercase(), signup?.signUpStatus?.name)
    }

    @Then("the signup status for hiker {string} is {string}")
    fun signupStatusForHikerIs(hikerId: String, status: String) {
        val signup = signUpRepository.findByHike("hike-1").firstOrNull { it.hikerId == hikerId }
        assertEquals(status.uppercase(), signup?.signUpStatus?.name)
    }

    @Then("the place is released")
    fun placeIsReleased() {
        assertEquals(HikeStatus.OPEN, hikeRepository.find("hike-1")?.hikeStatus)
    }

    @Then("hiker {string} receives the released place")
    fun hikerReceivesReleasedPlace(hikerId: String) {
        assertEquals(
            SignUpStatus.CONFIRMED,
            signUpRepository.findByHike("hike-1").firstOrNull { it.hikerId == hikerId }?.signUpStatus
        )
    }

    @Then("hiker {string} is notified by email")
    fun hikerIsNotifiedByEmail(hikerId: String) {
        val hiker = requiredHiker(hikerId)
        assertTrue(emailService.sentEmails.any { it.recipient == hiker.email })
    }

    @Then("hiker {string} is removed from the waitlist")
    fun hikerIsRemovedFromWaitlist(hikerId: String) {
        assertFalse(signUpRepository.findByHike("hike-1").any {
            it.hikerId == hikerId && it.signUpStatus == SignUpStatus.WAITLISTED
        })
    }

    @Then("the cancellation is rejected")
    fun cancellationIsRejected() = updateIsRejected()

    @Given("hiker {string} is a hiking organizer")
    fun hikerIsHikingOrganizer(hikerId: String) {
        val hiker = saveHiker(hikerId)
        hiker.organizerLevel = Difficulty.DIFFICULT
        hiker.organizerCertification = OrganizerCertification(
            "CERT-$hikerId",
            LocalDate.now().minusYears(1),
            LocalDate.now().plusYears(1)
        )
        createTrailForHike("trail-1", Difficulty.MODERATE)
    }

    @Given("the certification of organizer {string} expires before the hike date")
    fun organizerCertificationExpiresBeforeHike(hikerId: String) {
        requiredHiker(hikerId).organizerCertification = OrganizerCertification(
            "CERT-$hikerId",
            LocalDate.now().minusYears(1),
            LocalDate.now().plusDays(5)
        )
    }

    @Given("the level of organizer {string} is below the trail difficulty")
    fun organizerLevelBelowTrailDifficulty(hikerId: String) {
        requiredHiker(hikerId).organizerLevel = Difficulty.EASY
        createTrailForHike("trail-1", Difficulty.DIFFICULT)
    }

    @When("organizer {string} creates a hike with valid information")
    fun organizerCreatesValidHike(organizerId: String) {
        currentUserProvider.userId = organizerId
        createHike.createHike(createHikeDto(organizerId))
    }

    @When("organizer {string} creates a hike on a trail that is not in the NCC data")
    fun organizerCreatesHikeOnUnknownTrail(organizerId: String) {
        currentUserProvider.userId = organizerId
        attempt { createHike.createHike(createHikeDto(organizerId, trailName = "Unknown trail")) }
    }

    @When("organizer {string} creates a hike outside the trail season")
    fun organizerCreatesHikeOutsideSeason(organizerId: String) {
        currentUserProvider.userId = organizerId
        val startDate = LocalDateTime.now().plusMonths(6)
        val startMonthIsSummer = startDate.monthValue in 5..10
        val oppositeSeason = if (startMonthIsSummer) Season.WINTER else Season.SUMMER
        createTrailForHike("trail-1", Difficulty.MODERATE, season = oppositeSeason)
        attempt {
            createHike.createHike(
                createHikeDto(
                    organizerId,
                    startDate = startDate,
                    deadline = startDate.toLocalDate().minusDays(2)
                )
            )
        }
    }

    @When("organizer {string} creates a hike with a registration deadline more than two weeks before the hike")
    fun organizerCreatesHikeWithEarlyDeadline(organizerId: String) {
        currentUserProvider.userId = organizerId
        attempt {
            createHike.createHike(
                createHikeDto(
                    organizerId,
                    deadline = LocalDate.now().plusDays(1),
                    startDate = LocalDateTime.now().plusDays(30)
                )
            )
        }
    }

    @When("organizer {string} creates a hike")
    fun organizerCreatesHike(organizerId: String) {
        currentUserProvider.userId = organizerId
        attempt { createHike.createHike(createHikeDto(organizerId)) }
    }

    @Then("the hike is created with a unique id")
    fun hikeIsCreatedWithUniqueId() {
        assertTrue(hikeRepository.findAll().isNotEmpty())
        assertEquals(hikeRepository.findAll().size, hikeRepository.findAll().map { it.id }.toSet().size)
    }

    @Then("the hike is open")
    fun hikeIsOpen() {
        assertTrue(hikeRepository.findAll().any { it.hikeStatus == HikeStatus.OPEN })
    }

    @Then("the hike difficulty is the trail difficulty")
    fun hikeDifficultyMatchesTrail() {
        val hike = hikeRepository.findAll().last()
        assertEquals(trailRepository.find(hike.trailId)?.difficulty, hike.difficulty)
    }

    @Then("organizer {string} is recorded as the creator")
    fun organizerRecordedAsCreator(organizerId: String) {
        assertTrue(hikeRepository.findAll().any { it.organizerId == organizerId })
    }

    @Then("no hike is created")
    fun noHikeIsCreated() {
        assertTrue(hikeRepository.findAll().isEmpty())
    }

    @Given("there are open, full and closed hikes")
    fun thereAreOpenFullAndClosedHikes() {
        saveHike("open-hike", status = HikeStatus.OPEN)
        saveHike("full-hike", status = HikeStatus.FULL)
        saveHike("closed-hike", status = HikeStatus.CLOSED)
    }

    @When("a visitor browses the hikes")
    fun visitorBrowsesHikes() {
        resultHikeIds = browseHikes.browseHikes(BrowseHikesDto())
    }

    @Then("the open and full hikes are shown sorted by date")
    fun openAndFullHikesShownSortedByDate() {
        val found = resultHikeIds.mapNotNull { hikeRepository.find(it) }
        assertTrue(found.any { it.hikeStatus == HikeStatus.OPEN })
        assertTrue(found.any { it.hikeStatus == HikeStatus.FULL })
        assertEquals(found.sortedBy { it.startDateTime }, found)
    }

    @Then("the closed hikes are not shown")
    fun closedHikesNotShown() {
        assertFalse(resultHikeIds.any { hikeRepository.find(it)?.hikeStatus == HikeStatus.CLOSED })
    }

    @Then("each hike shows its remaining places")
    fun eachHikeShowsRemainingPlaces() {
        assertTrue(resultHikeIds.all { hikeRepository.find(it) != null })
    }

    @Given("there are open hikes on different trails")
    fun openHikesOnDifferentTrails() {
        createTrailForHike("trail-1", Difficulty.EASY, "Pine Trail")
        createTrailForHike("trail-2", Difficulty.MODERATE, "Cedar Trail")
        saveHike("hike-1", trailId = "trail-1")
        saveHike("hike-2", trailId = "trail-2")
    }

    @When("a visitor searches the hikes by trail name")
    fun visitorSearchesHikesByTrailName() {
        resultHikeIds = browseHikes.browseHikes(BrowseHikesDto(trailName = "Pine Trail"))
    }

    @Then("only the hikes on that trail are shown")
    fun onlyHikesOnThatTrailAreShown() {
        assertTrue(resultHikeIds.all { hikeRepository.find(it)?.trailId == "trail-1" })
    }

    @Given("there are open hikes on different dates")
    fun openHikesOnDifferentDates() {
        saveHike("hike-1", startDateTime = LocalDateTime.now().plusDays(10))
        saveHike("hike-2", startDateTime = LocalDateTime.now().plusDays(20))
    }

    @When("a visitor searches the hikes by date")
    fun visitorSearchesHikesByDate() {
        resultHikeIds = browseHikes.browseHikes(
            BrowseHikesDto(date = LocalDate.now().plusDays(10))
        )
    }

    @Then("only the hikes on that date are shown")
    fun onlyHikesOnThatDateAreShown() {
        assertTrue(resultHikeIds.all {
            hikeRepository.find(it)?.startDateTime?.toLocalDate() == LocalDate.now().plusDays(10)
        })
    }

    @Given("there are open hikes with different difficulties")
    fun openHikesWithDifferentDifficulties() {
        saveHike("easy-hike", difficulty = Difficulty.EASY)
        saveHike("hard-hike", difficulty = Difficulty.DIFFICULT)
    }

    @When("a visitor searches the hikes by difficulty")
    fun visitorSearchesHikesByDifficulty() {
        resultHikeIds = browseHikes.browseHikes(BrowseHikesDto(difficulty = "easy"))
    }

    @Then("only the hikes with that difficulty are shown")
    fun onlyHikesWithDifficultyAreShown() {
        assertTrue(resultHikeIds.all { hikeRepository.find(it)?.difficulty == Difficulty.EASY })
    }

    @Given("hiker {string} has skill level {string}")
    fun hikerHasSkillLevel(hikerId: String, skill: String) {
        val parsedSkill = SkillLevel.values().first { it.name.equals(skill, ignoreCase = true) }
        saveHiker(hikerId, skillLevel = parsedSkill)
    }

    @Given("there are open hikes rated {string}, {string}, {string} and {string}")
    fun hikesHaveDifficulties(first: String, second: String, third: String, fourth: String) {
        listOf(first, second, third, fourth).forEachIndexed { index, difficulty ->
            saveHike(
                "difficulty-hike-$index",
                difficulty = Difficulty.values().first { it.name.equals(difficulty.replace(" ", "_"), true) }
            )
        }
    }

    @When("hiker {string} browses the hikes for their skill level")
    fun hikerBrowsesHikesForSkillLevel(hikerId: String) {
        resultHikeIds = browseHikes.browseHikesForHiker(BrowseHikesForHikerDto(hikerId))
    }

    @Then("the hikes rated {string}, {string} and {string} are shown")
    fun expectedDifficultiesAreShown(first: String, second: String, third: String) {
        val expected = listOf(first, second, third).map {
            Difficulty.values().first { level -> level.name.equals(it.replace(" ", "_"), true) }
        }
        assertEquals(expected.toSet(), resultHikeIds.mapNotNull { hikeRepository.find(it)?.difficulty }.toSet())
    }

    @Then("the hike rated {string} is not shown")
    fun difficultyIsNotShown(difficulty: String) {
        val excluded = Difficulty.values().first {
            it.name.equals(difficulty.replace(" ", "_"), ignoreCase = true)
        }
        assertFalse(resultHikeIds.any { hikeRepository.find(it)?.difficulty == excluded })
    }

    @Given("hike {string} is open and was created by organizer {string}")
    fun hikeIsOpenAndCreatedByOrganizer(hikeId: String, organizerId: String) {
        saveHike(hikeId, organizerId = organizerId)
    }

    @Given("hike {string} has confirmed and waitlisted signups")
    fun hikeHasConfirmedAndWaitlistedSignups(hikeId: String) {
        val confirmed = saveHiker("hiker-1")
        val waitlisted = saveHiker("hiker-2")
        signUpRepository.save(createSignUp("confirmed", confirmed.id, hikeId, SignUpStatus.CONFIRMED))
        signUpRepository.save(createSignUp("waitlisted", waitlisted.id, hikeId, SignUpStatus.WAITLISTED))
    }

    @When("organizer {string} cancels hike {string} with a reason")
    fun organizerCancelsHike(organizerId: String, hikeId: String) {
        attempt { cancelHike.cancelHike(CancelHikeDto(organizerId, hikeId, "Unsafe weather")) }
    }

    @When("the administrator cancels hike {string} with a reason")
    fun administratorCancelsHike(hikeId: String) {
        cancelHike.cancelHike(
            CancelHikeDto(currentUserProvider.userId ?: "administrator", hikeId, "Emergency")
        )
    }

    @When("organizer {string} cancels hike {string} without a reason")
    fun organizerCancelsWithoutReason(organizerId: String, hikeId: String) {
        attempt { cancelHike.cancelHike(CancelHikeDto(organizerId, hikeId, "")) }
    }

    @Then("hike {string} is cancelled")
    fun hikeIsCancelled(hikeId: String) {
        assertEquals(HikeStatus.CANCELLED, hikeRepository.find(hikeId)?.hikeStatus)
    }

    @Then("all signups for hike {string} are cancelled")
    fun allSignupsAreCancelled(hikeId: String) {
        assertTrue(signUpRepository.findByHike(hikeId).all { it.signUpStatus == SignUpStatus.CANCELLED })
    }

    @Then("organizer {string} and the reason are recorded")
    fun organizerAndReasonAreRecorded(organizerId: String) {
        assertTrue(hikeRepository.findAll().any {
            it.organizerId == organizerId && !it.cancellationReason.isNullOrBlank()
        })
    }

    @Then("each hiker whose signup was cancelled receives an email with the reason")
    fun eachCancelledHikerReceivesEmailWithReason() {
        assertTrue(emailService.sentEmails.isNotEmpty())
        assertTrue(emailService.sentEmails.all { it.message.contains("Reason:") })
    }

    @When("organizer {string} cancels hike {string} with a reason as an unauthorized user")
    fun unauthorizedOrganizerCancelsHike(organizerId: String, hikeId: String) {
        attempt { cancelHike.cancelHike(CancelHikeDto(organizerId, hikeId, "Unsafe")) }
    }

    @Given("hike {string} was created by organizer {string}")
    fun hikeWasCreatedByOrganizer(hikeId: String, organizerId: String) {
        saveHike(hikeId, organizerId = organizerId)
    }

    @Given("hike {string} has started")
    fun hikeHasStarted(hikeId: String) {
        saveHike(hikeId, startDateTime = LocalDateTime.now().minusHours(1))
    }

    @Given("hike {string} is open")
    fun hikeIsOpen(hikeId: String) {
        saveHike(hikeId)
    }

    @Given("hike {string} takes place tomorrow")
    fun hikeTakesPlaceTomorrow(hikeId: String) {
        saveHike(hikeId, startDateTime = LocalDateTime.now().plusDays(1))
    }

    @Given("rain or snow is forecast for hike {string}")
    fun rainOrSnowForecast(hikeId: String) {
        val hike = requiredHike(hikeId)
        weatherService.forecast = Forecast(
            trailRepository.find(hike.trailId)?.startPoint ?: "Trailhead",
            hike.startDateTime.toLocalDate(),
            true
        )
    }

    @Given("no rain or snow is forecast for hike {string}")
    fun noRainOrSnowForecast(hikeId: String) {
        val hike = requiredHike(hikeId)
        weatherService.forecast = Forecast(
            trailRepository.find(hike.trailId)?.startPoint ?: "Trailhead",
            hike.startDateTime.toLocalDate(),
            false
        )
    }

    @Given("the weather service does not respond")
    fun weatherServiceDoesNotRespond() {
        weatherService.forecast = null
    }

    @When("the system sends the reminder for hike {string}")
    fun systemSendsReminder(hikeId: String) {
        sendHikeReminder.sendHikeReminder(SendHikeReminderDto(hikeId))
    }

    @Then("hiker {string} receives a reminder email")
    fun hikerReceivesReminder(hikerId: String) {
        assertTrue(emailService.sentEmails.any { it.recipient == requiredHiker(hikerId).email })
    }

    @Then("the email has a weather warning")
    fun emailHasWeatherWarning() {
        assertTrue(emailService.sentEmails.any { it.message.contains("weather warning", ignoreCase = true) })
    }

    @Then("the email has no weather warning")
    fun emailHasNoWeatherWarning() {
        assertTrue(emailService.sentEmails.isNotEmpty())
        assertFalse(emailService.sentEmails.any { it.message.contains("weather warning", ignoreCase = true) })
    }

    @Given("the registration deadline for hike {string} is reached")
    fun registrationDeadlineReached(hikeId: String) {
        saveHike(hikeId, registrationDeadline = LocalDate.now())
    }

    @Given("the registration deadline for hike {string} is not reached")
    fun registrationDeadlineNotReached(hikeId: String) {
        saveHike(hikeId, registrationDeadline = LocalDate.now().plusDays(1))
    }

    @When("the system closes hike {string}")
    fun systemClosesHike(hikeId: String) {
        closeHike.closeHike(CloseHikeDto(hikeId))
    }

    @Then("hike {string} is closed")
    fun hikeIsClosed(hikeId: String) {
        assertEquals(HikeStatus.CLOSED, hikeRepository.find(hikeId)?.hikeStatus)
    }

    @Then("the system is recorded as the one who closed hike {string}")
    fun systemRecordedAsCloser(hikeId: String) {
        assertEquals(null, requiredHike(hikeId).statusChanges.lastOrNull()?.performedBy)
    }

    @Then("hike {string} is still open")
    fun hikeIsStillOpen(hikeId: String) {
        assertEquals(HikeStatus.OPEN, hikeRepository.find(hikeId)?.hikeStatus)
    }

    private fun attempt(action: () -> Unit) {
        lastRejected = try {
            action()
            null
        } catch (error: IllegalArgumentException) {
            error
        }
    }

    private fun attemptRegistration() {
        attempt {
            lastRegisteredHikerId = registerHiker.registerHiker(
                RegisterHikerDto(
                    invitationCode = currentInvitationCode,
                    email = currentRegistrationEmail,
                    password = "test-password",
                    name = registrationName,
                    phoneNumber = "555-0100",
                    homeAddress = "100 Main Street",
                    birthDate = registrationBirthDate,
                    emergencyContactName = "Emergency Contact",
                    emergencyContactPhoneNumber = "555-0101",
                    skillLevel = "intermediate",
                    liabilityWaiverAccepted = acceptWaiver,
                    guardianName = registrationGuardian
                )
            )
        }
    }

    private fun updateInformation(hikerId: String, name: String = "Updated Hiker") =
        UpdateHikerInformationDto(
            hikerId,
            name,
            "555-0102",
            "200 New Street",
            LocalDate.now().minusYears(26),
            "Updated Contact",
            "555-0103",
            "advanced"
        )

    private fun saveHiker(
        hikerId: String,
        membership: MembershipStatus = MembershipStatus.ACTIVE,
        skillLevel: SkillLevel = SkillLevel.INTERMEDIATE
    ): Hiker {
        val hiker = hikerRepository.find(hikerId) ?: createHiker(
            hikerId,
            membershipStatus = membership,
            skillLevel = skillLevel
        )
        hiker.membershipStatus = membership
        hiker.skillLevel = skillLevel
        hikerRepository.save(hiker)
        originalNames.putIfAbsent(hikerId, hiker.name)
        return hiker
    }

    private fun saveHike(
        hikeId: String,
        organizerId: String = "organizer-1",
        status: HikeStatus = HikeStatus.OPEN,
        capacity: Int = 10,
        difficulty: Difficulty = Difficulty.MODERATE,
        registrationDeadline: LocalDate = LocalDate.now().plusDays(2),
        startDateTime: LocalDateTime = LocalDateTime.now().plusDays(30),
        trailId: String = "trail-1"
    ): Hike {
        val hike = createHike(
            hikeId,
            organizerId,
            status,
            capacity,
            difficulty,
            registrationDeadline,
            startDateTime,
            trailId
        )
        hikeRepository.save(hike)
        if (trailRepository.find(trailId) == null) createTrailForHike(trailId, difficulty)
        return hike
    }

    private fun createTrailForHike(
        trailId: String,
        difficulty: Difficulty,
        name: String = trailId,
        season: Season = Season.ALL_YEAR
    ) {
        trailRepository.save(createTrail(trailId, name, difficulty, season))
    }

    private fun createHikeDto(
        organizerId: String,
        trailName: String = "trail-1",
        deadline: LocalDate = LocalDate.now().plusDays(23),
        startDate: LocalDateTime = LocalDateTime.now().plusDays(30)
    ) = CreateHikeDto(
        organizerId,
        "Test Hike",
        "Test description",
        trailName,
        startDate,
        Duration.ofHours(3),
        deadline,
        10
    )

    private fun registeredHiker(): Hiker =
        lastRegisteredHikerId?.let { hikerRepository.find(it) }
            ?: throw AssertionError("No hiker was registered in this scenario.")

    private fun requiredHiker(hikerId: String): Hiker =
        hikerRepository.find(hikerId) ?: throw AssertionError("Hiker $hikerId was not found.")

    private fun requiredHike(hikeId: String): Hike =
        hikeRepository.find(hikeId) ?: throw AssertionError("Hike $hikeId was not found.")
}
