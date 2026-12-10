package seg3502.carhms.contracts.steps

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import seg3502.carhms.application.dtos.queries.BrowseHikesDto
import seg3502.carhms.application.dtos.queries.BrowseHikesForHikerDto
import seg3502.carhms.application.dtos.queries.CancelHikeDto
import seg3502.carhms.application.dtos.queries.CancelSignUpDto
import seg3502.carhms.application.dtos.queries.CloseHikeDto
import seg3502.carhms.application.dtos.queries.HikeDto
import seg3502.carhms.application.dtos.queries.RecordOrganizerCertificationDto
import seg3502.carhms.application.dtos.queries.SendHikeReminderDto
import seg3502.carhms.application.dtos.queries.SignUpForHikeDto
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
import seg3502.carhms.contracts.testStubs.factories.HikeFactoryStub
import seg3502.carhms.contracts.testStubs.factories.HikerFactoryStub
import seg3502.carhms.contracts.testStubs.factories.SignUpFactoryStub
import seg3502.carhms.contracts.testStubs.factories.UserAccountFactoryStub
import seg3502.carhms.contracts.testStubs.repositories.HikeRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.HikerRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.InvitationCodeRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.SignUpRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.TrailRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.UserAccountRepositoryStub
import seg3502.carhms.contracts.testStubs.services.CurrentUserProviderStub
import seg3502.carhms.contracts.testStubs.services.EmailServiceStub
import seg3502.carhms.contracts.testStubs.services.EventEmitterStub
import seg3502.carhms.contracts.testStubs.services.WeatherServiceStub
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.hikemanagement.entities.HikeStatus
import seg3502.carhms.domain.hikemanagement.entities.StatusChange
import seg3502.carhms.domain.hikemanagement.facade.implementation.HikeManagementFacadeImpl
import seg3502.carhms.domain.hikeregistration.entities.SignUp
import seg3502.carhms.domain.hikeregistration.entities.SignUpStatus
import seg3502.carhms.domain.hikeregistration.facade.implementation.HikeRegistrationFacadeImpl
import seg3502.carhms.domain.hikers.entities.EmergencyContact
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikers.entities.InvitationCode
import seg3502.carhms.domain.hikers.entities.MembershipStatus
import seg3502.carhms.domain.hikers.entities.OrganizerCertification
import seg3502.carhms.domain.hikers.entities.SkillLevel
import seg3502.carhms.domain.hikers.facade.implementation.HikerFacadeImpl
import seg3502.carhms.domain.identity.facade.implementation.IdentityFacadeImpl
import seg3502.carhms.domain.notifications.entities.Email
import seg3502.carhms.domain.notifications.facade.implementation.NotificationFacadeImpl
import seg3502.carhms.domain.trails.entities.Difficulty
import seg3502.carhms.domain.weather.entities.Forecast
import seg3502.carhms.domain.weather.facade.implementation.WeatherFacadeImpl
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StepsDefinition {
    // stubs
    private val hikeRepository = HikeRepositoryStub()
    private val hikerRepository = HikerRepositoryStub()
    private val signUpRepository = SignUpRepositoryStub()
    private val trailRepository = TrailRepositoryStub()
    private val userAccountRepository = UserAccountRepositoryStub()
    private val invitationCodeRepository = InvitationCodeRepositoryStub()
    private val currentUserProvider = CurrentUserProviderStub()
    private val emailService = EmailServiceStub()
    private val weatherService = WeatherServiceStub()
    private val eventEmitter = EventEmitterStub()

    // façades
    private val identityFacade = IdentityFacadeImpl(userAccountRepository, UserAccountFactoryStub(), eventEmitter)
    private val notificationFacade = NotificationFacadeImpl(emailService)
    private val hikeManagementFacade = HikeManagementFacadeImpl(
        hikeRepository, HikeFactoryStub(), trailRepository, hikerRepository, signUpRepository,
        identityFacade, notificationFacade, WeatherFacadeImpl(weatherService), eventEmitter
    )
    private val hikeRegistrationFacade = HikeRegistrationFacadeImpl(
        signUpRepository, SignUpFactoryStub(), hikeRepository, hikerRepository,
        notificationFacade, currentUserProvider, eventEmitter
    )
    private val hikerFacade = HikerFacadeImpl(
        hikerRepository, invitationCodeRepository, HikerFactoryStub(), identityFacade, currentUserProvider, eventEmitter
    )

    // cas d'utilisation
    private val createHike = CreateHikeImpl(hikeManagementFacade)
    private val cancelHike = CancelHikeImpl(hikeManagementFacade)
    private val closeHike = CloseHikeImpl(hikeManagementFacade)
    private val sendHikeReminder = SendHikeReminderImpl(hikeManagementFacade)
    private val browseHikes = BrowseHikesImpl(hikeManagementFacade)
    private val signUpForHike = SignUpForHikeImpl(hikeRegistrationFacade)
    private val cancelSignUp = CancelSignUpImpl(hikeRegistrationFacade)
    private val registerHiker = RegisterHikerImpl(hikerFacade)
    private val updateHiker = UpdateHikerImpl(hikerFacade)

    // ce qu'on garde entre les étapes d'un scénario
    private var exception: Exception? = null
    private var hikerId = ""
    private var hikeId = ""
    private var createdHikeId: String? = null
    private var shownHikes: List<HikeDto> = emptyList()
    private var lastEmail: Email? = null
    private var invitationCode = ""
    private var email = "toadette@example.com"
    private var birthDate: LocalDate = LocalDate.of(1990, 1, 1)
    private var guardianName: String? = null
    private var administratorId = ""
    private var certification: RecordOrganizerCertificationDto? = null
    private val hikersBefore = HashMap<String, StepsUtils.HikerInfo>()
    private val reason = "Bad weather"

    // les cas d'utilisation lancent IllegalArgumentException quand une règle n'est pas respectée
    private fun attempt(action: () -> Unit) {
        try {
            action()
        } catch (e: IllegalArgumentException) {
            exception = e
        }
    }

    private fun getOrCreateHiker(id: String): Hiker =
        hikerRepository.find(id) ?: StepsUtils.createHiker(hikerRepository, id)

    private fun getOrCreateOrganizer(id: String): Hiker =
        hikerRepository.find(id) ?: StepsUtils.createOrganizer(hikerRepository, id)

    private fun getOrCreateHike(id: String): Hike =
        hikeRepository.find(id) ?: StepsUtils.createHike(hikeRepository, id)

    // le sentier des données NCC utilisé par les tests
    private fun createNccTrail() {
        if (trailRepository.find("trail-1") == null) {
            StepsUtils.createTrail(trailRepository, "trail-1", "Moo Moo Meadows")
        }
    }

    private fun signUpOf(hikerId: String, hikeId: String): SignUp? =
        signUpRepository.findByHike(hikeId).firstOrNull { it.hikerId == hikerId }

    private fun shownIds(): List<String> = shownHikes.map { it.hikeId }

    // create hike

    @Given("hiker {string} is a hiking organizer")
    fun hikerIsAHikingOrganizer(organizerId: String) {
        StepsUtils.createOrganizer(hikerRepository, organizerId)
    }

    @Given("the certification of organizer {string} expires before the hike date")
    fun certificationExpiresBeforeTheHike(organizerId: String) {
        val organizer = hikerRepository.find(organizerId)!!
        organizer.organizerCertification = OrganizerCertification(
            "CERT-$organizerId",
            StepsUtils.hikeDate.minusYears(1),
            StepsUtils.hikeDate.minusDays(1)
        )
    }

    @Given("the level of organizer {string} is below the trail difficulty")
    fun organizerLevelIsBelowTheTrailDifficulty(organizerId: String) {
        // le sentier des tests est MODERATE
        hikerRepository.find(organizerId)!!.organizerLevel = Difficulty.EASY
    }

    @When("organizer {string} creates a hike with valid information")
    fun organizerCreatesAHikeWithValidInformation(organizerId: String) {
        organizerCreatesAHike(organizerId)
    }

    @When("organizer {string} creates a hike")
    fun organizerCreatesAHike(organizerId: String) {
        createNccTrail()
        attempt { createdHikeId = createHike.createHike(StepsUtils.createHikeDto(organizerId)) }
    }

    @When("organizer {string} creates a hike on a trail that is not in the NCC data")
    fun organizerCreatesAHikeOnAnUnknownTrail(organizerId: String) {
        createNccTrail()
        val hikeInfo = StepsUtils.createHikeDto(organizerId).copy(trailName = "Rainbow Road")
        attempt { createdHikeId = createHike.createHike(hikeInfo) }
    }

    @When("organizer {string} creates a hike outside the trail season")
    fun organizerCreatesAHikeOutsideTheSeason(organizerId: String) {
        createNccTrail()
        // le sentier des tests est ouvert l'été seulement
        val january = LocalDate.of(StepsUtils.hikeDate.year, 1, 15)
        val hikeInfo = StepsUtils.createHikeDto(organizerId).copy(
            startDateTime = january.atTime(9, 0),
            registrationDeadline = january.minusDays(3)
        )
        attempt { createdHikeId = createHike.createHike(hikeInfo) }
    }

    @When("organizer {string} creates a hike with a registration deadline more than two weeks before the hike")
    fun organizerCreatesAHikeWithAnEarlyDeadline(organizerId: String) {
        createNccTrail()
        val hikeInfo = StepsUtils.createHikeDto(organizerId).copy(
            registrationDeadline = StepsUtils.hikeDate.minusWeeks(3)
        )
        attempt { createdHikeId = createHike.createHike(hikeInfo) }
    }

    @Then("the hike is created with a unique id")
    fun theHikeIsCreatedWithAUniqueId() {
        assertNull(exception)
        assertNotNull(createdHikeId)
        assertNotNull(hikeRepository.find(createdHikeId!!))
        assertEquals(createdHikeId, eventEmitter.retrieveHikeCreatedEvent()?.hikeId)
    }

    @Then("the hike is open")
    fun theHikeIsOpen() {
        assertEquals(HikeStatus.OPEN, hikeRepository.find(createdHikeId!!)!!.hikeStatus)
    }

    @Then("the hike difficulty is the trail difficulty")
    fun theHikeDifficultyIsTheTrailDifficulty() {
        val trail = trailRepository.find("trail-1")!!
        assertEquals(trail.difficulty, hikeRepository.find(createdHikeId!!)!!.difficulty)
    }

    @Then("organizer {string} is recorded as the creator")
    fun organizerIsRecordedAsTheCreator(organizerId: String) {
        assertEquals(organizerId, hikeRepository.find(createdHikeId!!)!!.organizerId)
    }

    @Then("no hike is created")
    fun noHikeIsCreated() {
        assertNotNull(exception)
        assertTrue(hikeRepository.findAll().isEmpty())
    }

    // cancel hike

    @Given("hike {string} is open and was created by organizer {string}")
    fun hikeIsOpenAndWasCreatedBy(hikeId: String, organizerId: String) {
        getOrCreateOrganizer(organizerId)
        StepsUtils.createHike(hikeRepository, hikeId, organizerId = organizerId)
        this.hikeId = hikeId
    }

    @Given("hike {string} was created by organizer {string}")
    fun hikeWasCreatedBy(hikeId: String, organizerId: String) {
        hikeIsOpenAndWasCreatedBy(hikeId, organizerId)
    }

    @Given("hike {string} has confirmed and waitlisted signups")
    fun hikeHasConfirmedAndWaitlistedSignups(hikeId: String) {
        getOrCreateHiker("hiker-1")
        getOrCreateHiker("hiker-2")
        StepsUtils.createSignUp(signUpRepository, "hiker-1", hikeId, SignUpStatus.CONFIRMED)
        StepsUtils.createSignUp(signUpRepository, "hiker-2", hikeId, SignUpStatus.WAITLISTED)
    }

    @Given("hike {string} has started")
    fun hikeHasStarted(hikeId: String) {
        StepsUtils.changeHike(hikeRepository, hikeId, start = LocalDateTime.now().minusHours(1))
    }

    @When("organizer {string} cancels hike {string} with a reason")
    fun organizerCancelsHikeWithAReason(organizerId: String, hikeId: String) {
        val organizer = getOrCreateOrganizer(organizerId)
        this.hikeId = hikeId
        attempt { cancelHike.cancelHike(CancelHikeDto(organizer.userId, hikeId, reason)) }
    }

    @When("organizer {string} cancels hike {string} without a reason")
    fun organizerCancelsHikeWithoutAReason(organizerId: String, hikeId: String) {
        val organizer = getOrCreateOrganizer(organizerId)
        this.hikeId = hikeId
        attempt { cancelHike.cancelHike(CancelHikeDto(organizer.userId, hikeId, "")) }
    }

    @When("the administrator cancels hike {string} with a reason")
    fun theAdministratorCancelsHike(hikeId: String) {
        this.hikeId = hikeId
        attempt { cancelHike.cancelHike(CancelHikeDto(administratorId, hikeId, reason)) }
    }

    @Then("hike {string} is cancelled")
    fun hikeIsCancelled(hikeId: String) {
        assertNull(exception)
        assertEquals(HikeStatus.CANCELLED, hikeRepository.find(hikeId)!!.hikeStatus)
        assertEquals(hikeId, eventEmitter.retrieveHikeCancelledEvent()?.hikeId)
    }

    @Then("all signups for hike {string} are cancelled")
    fun allSignupsAreCancelled(hikeId: String) {
        val signUps = signUpRepository.findByHike(hikeId)
        assertFalse(signUps.isEmpty())
        assertTrue(signUps.all { it.signUpStatus == SignUpStatus.CANCELLED })
    }

    @Then("organizer {string} and the reason are recorded")
    fun organizerAndReasonAreRecorded(organizerId: String) {
        val hike = hikeRepository.find(hikeId)!!
        val organizer = hikerRepository.find(organizerId)!!
        assertEquals(reason, hike.cancellationReason)
        assertEquals(StatusChange(HikeStatus.CANCELLED, organizer.userId), hike.statusChanges.last())
    }

    @Then("each hiker whose signup was cancelled receives an email with the reason")
    fun eachHikerReceivesAnEmailWithTheReason() {
        for (signUp in signUpRepository.findByHike(hikeId)) {
            val hiker = hikerRepository.find(signUp.hikerId)!!
            assertTrue(emailService.sentEmails.any { it.recipient == hiker.email && it.message.contains(reason) })
        }
    }

    @Then("the cancellation is rejected")
    fun theCancellationIsRejected() {
        assertNotNull(exception)
    }

    // close hike

    @Given("hike {string} is open")
    fun hikeIsOpen(hikeId: String) {
        StepsUtils.createHike(hikeRepository, hikeId)
        this.hikeId = hikeId
    }

    @Given("the registration deadline for hike {string} is reached")
    fun theDeadlineIsReached(hikeId: String) {
        StepsUtils.changeHike(hikeRepository, hikeId, deadline = LocalDate.now())
    }

    @Given("the registration deadline for hike {string} is not reached")
    fun theDeadlineIsNotReached(hikeId: String) {
        StepsUtils.changeHike(hikeRepository, hikeId, deadline = LocalDate.now().plusDays(1))
    }

    @When("the system closes hike {string}")
    fun theSystemClosesHike(hikeId: String) {
        attempt { closeHike.closeHike(CloseHikeDto(hikeId)) }
    }

    @Then("hike {string} is closed")
    fun hikeIsClosed(hikeId: String) {
        assertNull(exception)
        assertEquals(HikeStatus.CLOSED, hikeRepository.find(hikeId)!!.hikeStatus)
        assertEquals(hikeId, eventEmitter.retrieveHikeClosedEvent()?.hikeId)
    }

    @Then("the system is recorded as the one who closed hike {string}")
    fun theSystemIsRecordedAsTheOneWhoClosed(hikeId: String) {
        // performedBy est null quand c'est le système
        assertEquals(StatusChange(HikeStatus.CLOSED, null), hikeRepository.find(hikeId)!!.statusChanges.last())
    }

    @Then("hike {string} is still open")
    fun hikeIsStillOpen(hikeId: String) {
        assertNotNull(exception)
        assertEquals(HikeStatus.OPEN, hikeRepository.find(hikeId)!!.hikeStatus)
    }

    // send hike reminder

    @Given("hike {string} takes place tomorrow")
    fun hikeTakesPlaceTomorrow(hikeId: String) {
        createNccTrail()
        StepsUtils.createHike(hikeRepository, hikeId, start = LocalDate.now().plusDays(1).atTime(9, 0))
    }

    @Given("hiker {string} has a confirmed signup for hike {string}")
    fun hikerHasAConfirmedSignup(hikerId: String, hikeId: String) {
        getOrCreateHiker(hikerId)
        getOrCreateHike(hikeId)
        StepsUtils.createSignUp(signUpRepository, hikerId, hikeId, SignUpStatus.CONFIRMED)
    }

    @Given("hike {string} is full")
    fun markHikeFullForCancellation(hikeId: String) {
        val hike = hikeRepository.find(hikeId) ?: throw AssertionError("Hike $hikeId was not found.")
        hike.markAsFull()
        hikeRepository.save(hike)
    }

    @Given("rain or snow is forecast for hike {string}")
    fun rainOrSnowIsForecast(hikeId: String) {
        val trail = trailRepository.find(hikeRepository.find(hikeId)!!.trailId)!!
        weatherService.forecast = Forecast(trail.startPoint, LocalDate.now().plusDays(1), true)
    }

    @Given("no rain or snow is forecast for hike {string}")
    fun noRainOrSnowIsForecast(hikeId: String) {
        val trail = trailRepository.find(hikeRepository.find(hikeId)!!.trailId)!!
        weatherService.forecast = Forecast(trail.startPoint, LocalDate.now().plusDays(1), false)
    }

    @Given("the weather service does not respond")
    fun theWeatherServiceDoesNotRespond() {
        weatherService.forecast = null
    }

    @When("the system sends the reminder for hike {string}")
    fun theSystemSendsTheReminder(hikeId: String) {
        attempt { sendHikeReminder.sendHikeReminder(SendHikeReminderDto(hikeId)) }
    }

    @Then("hiker {string} receives a reminder email")
    fun hikerReceivesAReminderEmail(hikerId: String) {
        assertNull(exception)
        val hiker = hikerRepository.find(hikerId)!!
        lastEmail = emailService.sentEmails.lastOrNull { it.recipient == hiker.email }
        assertNotNull(lastEmail)
        assertTrue(lastEmail!!.message.startsWith("Reminder"))
    }

    @Then("the email has a weather warning")
    fun theEmailHasAWeatherWarning() {
        assertTrue(lastEmail!!.message.contains("Weather warning"))
    }

    @Then("the email has no weather warning")
    fun theEmailHasNoWeatherWarning() {
        assertFalse(lastEmail!!.message.contains("Weather warning"))
    }

    // browse hikes

    @Given("there are open, full and closed hikes")
    fun thereAreOpenFullAndClosedHikes() {
        createNccTrail()
        val date = StepsUtils.hikeDate
        StepsUtils.createHike(hikeRepository, "hike-open", start = date.plusDays(2).atTime(9, 0), capacity = 5)
        StepsUtils.createHike(hikeRepository, "hike-full", start = date.atTime(9, 0), capacity = 1, status = HikeStatus.FULL)
        StepsUtils.createHike(hikeRepository, "hike-closed", start = date.plusDays(1).atTime(9, 0), status = HikeStatus.CLOSED)
        // 2 places prises sur 5 pour hike-open, 1 sur 1 pour hike-full
        StepsUtils.createSignUp(signUpRepository, "hiker-1", "hike-open", SignUpStatus.CONFIRMED)
        StepsUtils.createSignUp(signUpRepository, "hiker-2", "hike-open", SignUpStatus.CONFIRMED)
        StepsUtils.createSignUp(signUpRepository, "hiker-3", "hike-full", SignUpStatus.CONFIRMED)
    }

    @Given("there are open hikes on different trails")
    fun thereAreOpenHikesOnDifferentTrails() {
        StepsUtils.createTrail(trailRepository, "trail-1", "Moo Moo Meadows")
        StepsUtils.createTrail(trailRepository, "trail-2", "Mushroom Gorge")
        StepsUtils.createHike(hikeRepository, "hike-1", trailId = "trail-1")
        StepsUtils.createHike(hikeRepository, "hike-2", trailId = "trail-2")
    }

    @Given("there are open hikes on different dates")
    fun thereAreOpenHikesOnDifferentDates() {
        val date = StepsUtils.hikeDate
        StepsUtils.createHike(hikeRepository, "hike-1", start = date.atTime(9, 0))
        StepsUtils.createHike(hikeRepository, "hike-2", start = date.plusDays(1).atTime(9, 0))
    }

    @Given("there are open hikes with different difficulties")
    fun thereAreOpenHikesWithDifferentDifficulties() {
        StepsUtils.createHike(hikeRepository, "hike-1", difficulty = Difficulty.EASY)
        StepsUtils.createHike(hikeRepository, "hike-2", difficulty = Difficulty.DIFFICULT)
    }

    @When("a visitor browses the hikes")
    fun aVisitorBrowsesTheHikes() {
        shownHikes = browseHikes.browseHikes(BrowseHikesDto())
    }

    @When("a visitor searches the hikes by trail name")
    fun aVisitorSearchesByTrailName() {
        shownHikes = browseHikes.browseHikes(BrowseHikesDto(trailName = "Moo Moo Meadows"))
    }

    @When("a visitor searches the hikes by date")
    fun aVisitorSearchesByDate() {
        shownHikes = browseHikes.browseHikes(BrowseHikesDto(date = StepsUtils.hikeDate))
    }

    @When("a visitor searches the hikes by difficulty")
    fun aVisitorSearchesByDifficulty() {
        shownHikes = browseHikes.browseHikes(BrowseHikesDto(difficulty = "easy"))
    }

    @Then("the open and full hikes are shown sorted by date")
    fun theOpenAndFullHikesAreShownSortedByDate() {
        assertEquals(listOf("hike-full", "hike-open"), shownIds())
    }

    @Then("the closed hikes are not shown")
    fun theClosedHikesAreNotShown() {
        assertFalse(shownIds().contains("hike-closed"))
    }

    @Then("each hike shows its remaining places")
    fun eachHikeShowsItsRemainingPlaces() {
        assertEquals(0, shownHikes.first { it.hikeId == "hike-full" }.remainingPlaces)
        assertEquals(3, shownHikes.first { it.hikeId == "hike-open" }.remainingPlaces)
    }

    @Then("only the hikes on that trail are shown")
    fun onlyTheHikesOnThatTrailAreShown() {
        assertEquals(listOf("hike-1"), shownIds())
    }

    @Then("only the hikes on that date are shown")
    fun onlyTheHikesOnThatDateAreShown() {
        assertEquals(listOf("hike-1"), shownIds())
    }

    @Then("only the hikes with that difficulty are shown")
    fun onlyTheHikesWithThatDifficultyAreShown() {
        assertEquals(listOf("hike-1"), shownIds())
    }

    // browse hikes for hiker

    @Given("hiker {string} has skill level {string}")
    fun hikerHasSkillLevel(hikerId: String, skillLevel: String) {
        StepsUtils.createHiker(hikerRepository, hikerId, skillLevel = SkillLevel.valueOf(skillLevel.uppercase()))
    }

    @Given("there are open hikes rated {string}, {string}, {string} and {string}")
    fun thereAreOpenHikesRated(first: String, second: String, third: String, fourth: String) {
        StepsUtils.createHike(hikeRepository, "hike-1", difficulty = StepsUtils.toDifficulty(first))
        StepsUtils.createHike(hikeRepository, "hike-2", difficulty = StepsUtils.toDifficulty(second))
        StepsUtils.createHike(hikeRepository, "hike-3", difficulty = StepsUtils.toDifficulty(third))
        StepsUtils.createHike(hikeRepository, "hike-4", difficulty = StepsUtils.toDifficulty(fourth))
    }

    @When("hiker {string} browses the hikes for their skill level")
    fun hikerBrowsesTheHikesForTheirSkillLevel(hikerId: String) {
        shownHikes = browseHikes.browseHikesForHiker(BrowseHikesForHikerDto(hikerId))
    }

    @Then("the hikes rated {string}, {string} and {string} are shown")
    fun theHikesRatedAreShown(first: String, second: String, third: String) {
        val expected = listOf(first, second, third).map { StepsUtils.toDifficulty(it).name }.toSet()
        assertEquals(expected, shownHikes.map { it.difficulty }.toSet())
    }

    @Then("the hike rated {string} is not shown")
    fun theHikeRatedIsNotShown(difficulty: String) {
        assertTrue(shownHikes.none { it.difficulty == StepsUtils.toDifficulty(difficulty).name })
    }

    // sign up for hike

    @Given("hiker {string} has an active membership")
    fun hikerHasAnActiveMembership(hikerId: String) {
        StepsUtils.createHiker(hikerRepository, hikerId)
        this.hikerId = hikerId
    }

    @Given("hiker {string} has an inactive membership")
    fun hikerHasAnInactiveMembership(hikerId: String) {
        StepsUtils.createHiker(hikerRepository, hikerId, membershipStatus = MembershipStatus.EXPIRED)
        this.hikerId = hikerId
    }

    @Given("hike {string} is open with one place available")
    fun hikeIsOpenWithOnePlace(hikeId: String) {
        StepsUtils.createHike(hikeRepository, hikeId, capacity = 1)
        this.hikeId = hikeId
    }

    @Given("hike {string} is full and registration is still open")
    fun hikeIsFull(hikeId: String) {
        StepsUtils.createHike(hikeRepository, hikeId, capacity = 1, status = HikeStatus.FULL)
        getOrCreateHiker("hiker-9")
        StepsUtils.createSignUp(signUpRepository, "hiker-9", hikeId, SignUpStatus.CONFIRMED)
        this.hikeId = hikeId
    }

    @Given("the hike difficulty is at most one level above the hiker's skill level")
    fun theHikeDifficultyIsAtMostOneLevelAbove() {
        val hiker = hikerRepository.find(hikerId)!!
        val difficulty = Difficulty.values()[hiker.skillLevel.ordinal + 1]
        StepsUtils.changeHike(hikeRepository, hikeId, difficulty = difficulty)
    }

    @Given("hike {string} is more than one level above the hiker's skill level")
    fun hikeIsMoreThanOneLevelAbove(hikeId: String) {
        val hiker = hikerRepository.find(hikerId)!!
        val difficulty = Difficulty.values()[hiker.skillLevel.ordinal + 2]
        StepsUtils.createHike(hikeRepository, hikeId, difficulty = difficulty)
    }

    @Given("hike {string} is closed or cancelled")
    fun hikeIsClosedOrCancelled(hikeId: String) {
        StepsUtils.createHike(hikeRepository, hikeId, status = HikeStatus.CLOSED)
    }

    @Given("hiker {string} already has a signup for hike {string}")
    fun hikerAlreadyHasASignup(hikerId: String, hikeId: String) {
        hikerHasAConfirmedSignup(hikerId, hikeId)
    }

    @When("hiker {string} signs up for hike {string}")
    fun hikerSignsUpForHike(hikerId: String, hikeId: String) {
        val hiker = getOrCreateHiker(hikerId)
        getOrCreateHike(hikeId)
        this.hikerId = hikerId
        this.hikeId = hikeId
        currentUserProvider.userId = hiker.userId
        attempt { signUpForHike.signUpForHike(SignUpForHikeDto(hikerId, hikeId)) }
    }

    @When("hiker {string} signs up for hike {string} again")
    fun hikerSignsUpForHikeAgain(hikerId: String, hikeId: String) {
        hikerSignsUpForHike(hikerId, hikeId)
    }

    @Then("a confirmed signup is created for hiker {string} and hike {string}")
    fun aConfirmedSignupIsCreated(hikerId: String, hikeId: String) {
        assertNull(exception)
        assertEquals(SignUpStatus.CONFIRMED, signUpOf(hikerId, hikeId)?.signUpStatus)
        assertEquals(hikerId, eventEmitter.retrieveSignUpCreatedEvent()?.hikerId)
    }

    @Then("a confirmation email is sent")
    fun aConfirmationEmailIsSent() {
        val hiker = hikerRepository.find(hikerId)!!
        assertTrue(emailService.sentEmails.contains(Email(hiker.email, "Your signup is confirmed.")))
    }

    @Then("hiker {string} is added to the waitlist for hike {string}")
    fun hikerIsAddedToTheWaitlist(hikerId: String, hikeId: String) {
        assertNull(exception)
        assertEquals(SignUpStatus.WAITLISTED, signUpOf(hikerId, hikeId)?.signUpStatus)
    }

    @Then("the waitlist confirmation email states position {int}")
    fun waitlistConfirmationEmailStatesPosition(position: Int) {
        val hiker = hikerRepository.find(hikerId)!!
        assertTrue(
            emailService.sentEmails.contains(
                Email(hiker.email, "You are on the waitlist. Your position is $position.")
            )
        )
    }

    @Then("no additional signup is created")
    fun noAdditionalSignupIsCreated() {
        assertNotNull(exception)
        assertEquals(1, signUpRepository.findByHike(hikeId).count { it.hikerId == hikerId })
    }

    @Then("no signup is created")
    fun noSignupIsCreated() {
        assertNotNull(exception)
        assertNull(signUpOf(hikerId, hikeId))
    }

    // cancel sign up

    @Given("registration for hike {string} has not reached its deadline")
    fun registrationHasNotReachedItsDeadline(hikeId: String) {
        StepsUtils.changeHike(hikeRepository, hikeId, deadline = LocalDate.now().plusDays(7))
    }

    @Given("registration deadline for hike {string} has passed")
    fun registrationDeadlineHasPassed(hikeId: String) {
        StepsUtils.changeHike(hikeRepository, hikeId, deadline = LocalDate.now().minusDays(1))
    }

    @Given("no hikers are on the waitlist")
    fun noHikersAreOnTheWaitlist() {
        // rien à créer, la liste d'attente est vide
    }

    @Given("hiker {string} is first on the waitlist for hike {string}")
    fun hikerIsFirstOnTheWaitlist(hikerId: String, hikeId: String) {
        getOrCreateHiker(hikerId)
        StepsUtils.createSignUp(signUpRepository, hikerId, hikeId, SignUpStatus.WAITLISTED)
    }

    @Given("hiker {string} is on the waitlist for hike {string}")
    fun hikerIsOnTheWaitlist(hikerId: String, hikeId: String) {
        getOrCreateHike(hikeId)
        hikerIsFirstOnTheWaitlist(hikerId, hikeId)
    }

    @Given("hiker {string} has no confirmed or waitlisted signup for hike {string}")
    fun hikerHasNoSignup(hikerId: String, hikeId: String) {
        getOrCreateHiker(hikerId)
        getOrCreateHike(hikeId)
    }

    @When("hiker {string} cancels the signup for hike {string}")
    fun hikerCancelsTheSignup(hikerId: String, hikeId: String) {
        val hiker = hikerRepository.find(hikerId)!!
        this.hikerId = hikerId
        this.hikeId = hikeId
        currentUserProvider.userId = hiker.userId
        attempt { cancelSignUp.cancelSignUp(CancelSignUpDto(hikerId, hikeId)) }
    }

    @When("hiker {string} attempts to cancel the signup for hike {string}")
    fun hikerAttemptsToCancelTheSignup(hikerId: String, hikeId: String) {
        hikerCancelsTheSignup(hikerId, hikeId)
    }

    @Then("the signup status is {string}")
    fun theSignupStatusIs(status: String) {
        theSignupStatusForHikerIs(hikerId, status)
    }

    @Then("the signup status for hiker {string} is {string}")
    fun theSignupStatusForHikerIs(hikerId: String, status: String) {
        assertNull(exception)
        assertEquals(SignUpStatus.valueOf(status.uppercase()), signUpOf(hikerId, hikeId)?.signUpStatus)
    }

    @Then("the place is released")
    fun thePlaceIsReleased() {
        assertEquals(0, signUpRepository.findByHike(hikeId).count { it.signUpStatus == SignUpStatus.CONFIRMED })
        assertEquals(HikeStatus.OPEN, hikeRepository.find(hikeId)!!.hikeStatus)
    }

    @Then("no HikeReopened event is emitted")
    fun noHikeReopenedEventIsEmitted() {
        assertNull(eventEmitter.retrieveHikeReopenedEvent())
    }

    @Then("hike {string} is reopened")
    fun hikeIsReopened(hikeId: String) {
        assertEquals(HikeStatus.OPEN, hikeRepository.find(hikeId)!!.hikeStatus)
        assertNotNull(eventEmitter.retrieveHikeReopenedEvent())
    }

    @Then("hiker {string} receives the released place")
    fun hikerReceivesTheReleasedPlace(hikerId: String) {
        assertEquals(SignUpStatus.CONFIRMED, signUpOf(hikerId, hikeId)?.signUpStatus)
        assertNotNull(eventEmitter.retrieveSignUpConfirmedEvent())
    }

    @Then("hiker {string} is notified by email")
    fun hikerIsNotifiedByEmail(hikerId: String) {
        val hiker = hikerRepository.find(hikerId)!!
        assertTrue(emailService.sentEmails.any { it.recipient == hiker.email })
    }

    @Then("hiker {string} is removed from the waitlist")
    fun hikerIsRemovedFromTheWaitlist(hikerId: String) {
        assertTrue(signUpRepository.findByHike(hikeId).none {
            it.hikerId == hikerId && it.signUpStatus == SignUpStatus.WAITLISTED
        })
    }

    // register hiker

    @Given("an unused invitation code {string}")
    fun anUnusedInvitationCode(code: String) {
        invitationCodeRepository.save(InvitationCode(code, false))
        invitationCode = code
    }

    @Given("invitation code {string} is not valid")
    fun invitationCodeIsNotValid(code: String) {
        // le code n'est pas sauvé, donc il n'existe pas
        invitationCode = code
    }

    @Given("no hiker is registered with email {string}")
    fun noHikerIsRegisteredWithEmail(email: String) {
        assertNull(hikerRepository.findByEmail(email))
        this.email = email
    }

    @Given("a hiker is already registered with email {string}")
    fun aHikerIsAlreadyRegisteredWithEmail(email: String) {
        StepsUtils.createHiker(hikerRepository, "hiker-1", email = email)
    }

    @Given("the visitor is at least 18 years old")
    fun theVisitorIsAnAdult() {
        birthDate = LocalDate.of(1990, 1, 1)
    }

    @Given("the visitor is under 18 years old")
    fun theVisitorIsAMinor() {
        birthDate = LocalDate.now().minusYears(15)
    }

    @When("the visitor registers with valid hiker information and accepts the liability waiver")
    fun theVisitorRegisters() {
        attempt { registerHiker.registerHiker(StepsUtils.registerHikerDto(invitationCode, email, birthDate)) }
    }

    @When("the visitor registers with a guardian named {string}")
    fun theVisitorRegistersWithAGuardian(name: String) {
        // l'inscription est faite à l'étape suivante, quand le tuteur accepte la renonciation
        guardianName = name
    }

    @When("the guardian accepts the liability waiver")
    fun theGuardianAcceptsTheWaiver() {
        attempt {
            registerHiker.registerHiker(StepsUtils.registerHikerDto(invitationCode, email, birthDate, guardianName))
        }
    }

    @When("the visitor attempts to register with invitation code {string}")
    fun theVisitorAttemptsToRegisterWithCode(code: String) {
        attempt { registerHiker.registerHiker(StepsUtils.registerHikerDto(code, email, birthDate)) }
    }

    @When("the visitor attempts to register with email {string}")
    fun theVisitorAttemptsToRegisterWithEmail(email: String) {
        this.email = email
        attempt { registerHiker.registerHiker(StepsUtils.registerHikerDto(invitationCode, email, birthDate)) }
    }

    @When("the visitor attempts to register without all required information")
    fun theVisitorAttemptsToRegisterWithoutAllInformation() {
        val hikerInfo = StepsUtils.registerHikerDto(invitationCode, email, birthDate).copy(name = "", phoneNumber = "")
        attempt { registerHiker.registerHiker(hikerInfo) }
    }

    @When("the visitor refuses the liability waiver")
    fun theVisitorRefusesTheWaiver() {
        val hikerInfo = StepsUtils.registerHikerDto(invitationCode, email, birthDate, waiverAccepted = false)
        attempt { registerHiker.registerHiker(hikerInfo) }
    }

    @Then("a hiker with email {string} is created")
    fun aHikerWithEmailIsCreated(email: String) {
        assertNull(exception)
        val hiker = hikerRepository.findByEmail(email)
        assertNotNull(hiker)
        assertEquals(hiker.id, eventEmitter.retrieveHikerCreatedEvent()?.hikerId)
    }

    @Then("the hiker's membership status is {string}")
    fun theHikersMembershipStatusIs(status: String) {
        assertEquals(MembershipStatus.valueOf(status.uppercase()), hikerRepository.findByEmail(email)!!.membershipStatus)
    }

    @Then("the liability waiver acceptance is recorded")
    fun theWaiverAcceptanceIsRecorded() {
        assertTrue(hikerRepository.findByEmail(email)!!.liabilityWaiverAccepted)
    }

    @Then("invitation code {string} is marked as used")
    fun invitationCodeIsMarkedAsUsed(code: String) {
        assertTrue(invitationCodeRepository.find(code)!!.used)
    }

    @Then("the guardian's name and waiver acceptance are recorded")
    fun theGuardianNameAndWaiverAreRecorded() {
        val hiker = hikerRepository.findByEmail(email)!!
        assertEquals(guardianName, hiker.guardianName)
        assertTrue(hiker.liabilityWaiverAccepted)
    }

    @Then("no hiker is created")
    fun noHikerIsCreated() {
        assertNotNull(exception)
        assertNull(hikerRepository.findByEmail(email))
    }

    @Then("no additional hiker is created")
    fun noAdditionalHikerIsCreated() {
        assertNotNull(exception)
        // le seul randonneur avec ce courriel est celui qui existait déjà
        assertEquals("hiker-1", hikerRepository.findByEmail(email)?.id)
    }

    @Then("invitation code {string} remains unused")
    fun invitationCodeRemainsUnused(code: String) {
        assertFalse(invitationCodeRepository.find(code)!!.used)
    }

    // update hiker information, update membership status, record organizer certification

    @Given("hiker {string} is registered")
    fun hikerIsRegistered(hikerId: String) {
        val hiker = StepsUtils.createHiker(hikerRepository, hikerId)
        hikersBefore[hikerId] = StepsUtils.hikerInfo(hiker)
    }

    @Given("hiker {string} and hiker {string} are registered")
    fun twoHikersAreRegistered(firstHikerId: String, secondHikerId: String) {
        hikerIsRegistered(firstHikerId)
        hikerIsRegistered(secondHikerId)
    }

    @Given("the authenticated user is hiker {string}")
    fun theAuthenticatedUserIsHiker(hikerId: String) {
        currentUserProvider.userId = hikerRepository.find(hikerId)!!.userId
        this.hikerId = hikerId
    }

    @Given("the authenticated user is an administrator")
    fun theAuthenticatedUserIsAnAdministrator() {
        administratorId = StepsUtils.createAdministrator(userAccountRepository).id
        currentUserProvider.userId = administratorId
    }

    @When("the hiker updates their permitted profile information")
    fun theHikerUpdatesTheirInformation() {
        attempt { updateHiker.updateHikerInformation(StepsUtils.updateHikerDto(hikerId)) }
    }

    @When("the user attempts to update hiker {string}")
    fun theUserAttemptsToUpdateHiker(hikerId: String) {
        attempt { updateHiker.updateHikerInformation(StepsUtils.updateHikerDto(hikerId)) }
    }

    @When("the hiker submits invalid profile information")
    fun theHikerSubmitsInvalidInformation() {
        val hikerInfo = StepsUtils.updateHikerDto(hikerId).copy(name = "", phoneNumber = "")
        attempt { updateHiker.updateHikerInformation(hikerInfo) }
    }

    @Then("the hiker's submitted information is updated")
    fun theHikersInformationIsUpdated() {
        assertNull(exception)
        val hikerInfo = StepsUtils.updateHikerDto(hikerId)
        val hiker = hikerRepository.find(hikerId)!!
        assertEquals(hikerInfo.name, hiker.name)
        assertEquals(hikerInfo.phoneNumber, hiker.phoneNumber)
        assertEquals(hikerInfo.homeAddress, hiker.homeAddress)
        assertEquals(hikerInfo.birthDate, hiker.birthDate)
        assertEquals(EmergencyContact(hikerInfo.emergencyContactName, hikerInfo.emergencyContactPhoneNumber), hiker.emergencyContact)
        assertEquals(SkillLevel.INTERMEDIATE, hiker.skillLevel)
        assertEquals(hikerId, eventEmitter.retrieveHikerUpdatedEvent()?.hikerId)
    }

    @Then("the hiker's email address remains unchanged")
    fun theHikersEmailRemainsUnchanged() {
        assertEquals(hikersBefore[hikerId]!!.email, hikerRepository.find(hikerId)!!.email)
    }

    @Then("the update is rejected")
    fun theUpdateIsRejected() {
        assertNotNull(exception)
    }

    @Then("hiker {string} remains unchanged")
    fun hikerRemainsUnchanged(hikerId: String) {
        assertEquals(hikersBefore[hikerId], StepsUtils.hikerInfo(hikerRepository.find(hikerId)!!))
    }

    @When("the administrator changes hiker {string} membership status to {string}")
    fun theAdministratorChangesMembershipStatus(hikerId: String, status: String) {
        attempt { updateHiker.updateMembershipStatus(UpdateMembershipStatusDto(hikerId, status)) }
    }

    @When("the user attempts to change hiker {string} membership status")
    fun theUserAttemptsToChangeMembershipStatus(hikerId: String) {
        attempt { updateHiker.updateMembershipStatus(UpdateMembershipStatusDto(hikerId, "suspended")) }
    }

    @Then("hiker {string} membership status is {string}")
    fun hikerMembershipStatusIs(hikerId: String, status: String) {
        assertNull(exception)
        assertEquals(MembershipStatus.valueOf(status.uppercase()), hikerRepository.find(hikerId)!!.membershipStatus)
        assertEquals(hikerId, eventEmitter.retrieveMembershipStatusUpdatedEvent()?.hikerId)
    }

    @Then("hiker {string} membership status remains unchanged")
    fun hikerMembershipStatusRemainsUnchanged(hikerId: String) {
        assertEquals(hikersBefore[hikerId]!!.membershipStatus, hikerRepository.find(hikerId)!!.membershipStatus)
    }

    @When("the administrator records a valid certification for hiker {string}")
    fun theAdministratorRecordsAValidCertification(hikerId: String) {
        this.hikerId = hikerId
        certification = StepsUtils.certificationDto(hikerId)
        attempt { updateHiker.recordOrganizerCertification(certification!!) }
    }

    @When("the administrator submits invalid certification information for hiker {string}")
    fun theAdministratorSubmitsInvalidCertification(hikerId: String) {
        val certificationInfo = StepsUtils.certificationDto(hikerId).copy(certificateNumber = "")
        attempt { updateHiker.recordOrganizerCertification(certificationInfo) }
    }

    @When("the user attempts to record a certification for hiker {string}")
    fun theUserAttemptsToRecordACertification(hikerId: String) {
        attempt { updateHiker.recordOrganizerCertification(StepsUtils.certificationDto(hikerId)) }
    }

    @Then("the certification number and its issue and expiration dates are recorded")
    fun theCertificationIsRecorded() {
        assertNull(exception)
        val certificationInfo = certification!!
        val expected = OrganizerCertification(
            certificationInfo.certificateNumber,
            certificationInfo.issueDate,
            certificationInfo.expirationDate
        )
        assertEquals(expected, hikerRepository.find(hikerId)!!.organizerCertification)
    }

    @Then("the organizer level is recorded")
    fun theOrganizerLevelIsRecorded() {
        assertEquals(StepsUtils.toDifficulty(certification!!.organizerLevel), hikerRepository.find(hikerId)!!.organizerLevel)
    }

    @Then("hiker {string} is recognized as a hiking organizer")
    fun hikerIsRecognizedAsAnOrganizer(hikerId: String) {
        val hiker = hikerRepository.find(hikerId)!!
        assertNotNull(hiker.organizerCertification)
        assertNotNull(hiker.organizerLevel)
        assertEquals(hikerId, eventEmitter.retrieveOrganizerCertificationRecordedEvent()?.hikerId)
    }

    @Then("the certification update is rejected")
    fun theCertificationUpdateIsRejected() {
        assertNotNull(exception)
    }

    @Then("hiker {string} is not recognized as a hiking organizer")
    fun hikerIsNotRecognizedAsAnOrganizer(hikerId: String) {
        assertNull(hikerRepository.find(hikerId)!!.organizerCertification)
    }
}
