package seg3502.carhms.domain.hikeregistration.facade

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import seg3502.carhms.application.dtos.queries.CancelSignUpDto
import seg3502.carhms.application.dtos.queries.SignUpForHikeDto
import seg3502.carhms.contracts.testStubs.factories.SignUpFactoryStub
import seg3502.carhms.contracts.testStubs.repositories.HikerRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.HikeRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.SignUpRepositoryStub
import seg3502.carhms.contracts.testStubs.services.CurrentUserProviderStub
import seg3502.carhms.contracts.testStubs.services.EmailServiceStub
import seg3502.carhms.contracts.testStubs.services.EventEmitterStub
import seg3502.carhms.domain.hikers.entities.EmergencyContact
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikers.entities.MembershipStatus
import seg3502.carhms.domain.hikers.entities.SkillLevel
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.hikemanagement.entities.HikeStatus
import seg3502.carhms.domain.hikeregistration.entities.SignUp
import seg3502.carhms.domain.hikeregistration.entities.SignUpStatus
import seg3502.carhms.domain.hikeregistration.facade.implementation.HikeRegistrationFacadeImpl
import seg3502.carhms.domain.notifications.facade.implementation.NotificationFacadeImpl
import seg3502.carhms.domain.trails.entities.Difficulty
import java.time.LocalDate
import java.time.Duration
import java.time.LocalDateTime

class HikeRegistrationFacadeImplTest {
    private val hikerRepository = HikerRepositoryStub()
    private val hikeRepository = HikeRepositoryStub()
    private val signUpRepository = SignUpRepositoryStub()
    private val emailService = EmailServiceStub()
    private val eventEmitter = EventEmitterStub()
    private val currentUserProvider = CurrentUserProviderStub()
    private val facade = HikeRegistrationFacadeImpl(
        hikerRepository,
        hikeRepository,
        signUpRepository,
        SignUpFactoryStub(),
        NotificationFacadeImpl(emailService),
        currentUserProvider,
        eventEmitter
    )

    @Test
    fun `signing up takes last available place and sends confirmation`() {
        val hiker = makeHiker("hiker-1", userId = "user-1")
        val hike = makeHike("hike-1", capacity = 1, difficulty = Difficulty.MODERATE)
        hikerRepository.save(hiker)
        hikeRepository.save(hike)
        currentUserProvider.userId = hiker.userId

        facade.signUpForHike(SignUpForHikeDto(hiker.id, hike.id))

        val signUp = signUpRepository.findByHike(hike.id).single()
        assertEquals(SignUpStatus.CONFIRMED, signUp.signUpStatus)
        assertEquals(HikeStatus.FULL, hike.hikeStatus)
        assertTrue(emailService.sentEmails.single().message.contains("confirmed"))
        assertEquals(signUp.id, eventEmitter.retrieveSignUpCreatedEvent()?.signUpId)
        assertEquals(hike.id, eventEmitter.retrieveHikeFilledEvent()?.hikeId)
    }

    @Test
    fun `signing up for a full hike adds hiker to waitlist`() {
        val hiker = makeHiker("hiker-1", userId = "user-1")
        val hike = makeHike("hike-1", status = HikeStatus.FULL, capacity = 1)
        hikerRepository.save(hiker)
        hikeRepository.save(hike)
        signUpRepository.save(makeSignUp("confirmed-1", "other-hiker", hike.id, SignUpStatus.CONFIRMED))
        currentUserProvider.userId = hiker.userId

        facade.signUpForHike(SignUpForHikeDto(hiker.id, hike.id))

        assertEquals(
            SignUpStatus.WAITLISTED,
            signUpRepository.findByHike(hike.id).first { it.hikerId == hiker.id }.signUpStatus
        )
        assertTrue(emailService.sentEmails.single().message.contains("waitlist"))
        assertTrue(eventEmitter.retrieveHikeFilledEvent() == null)
    }

    @Test
    fun `cancelling confirmed signup promotes earliest waitlisted hiker`() {
        val confirmedHiker = makeHiker("hiker-1", userId = "user-1")
        val waitingHiker = makeHiker("hiker-2", userId = "user-2")
        val hike = makeHike("hike-1", status = HikeStatus.FULL, capacity = 1)
        hikerRepository.save(confirmedHiker)
        hikerRepository.save(waitingHiker)
        hikeRepository.save(hike)
        val confirmed = makeSignUp(
            "confirmed-1",
            confirmedHiker.id,
            hike.id,
            SignUpStatus.CONFIRMED,
            LocalDateTime.now().minusHours(2)
        )
        val earliestWaitlist = makeSignUp(
            "waitlisted-1",
            waitingHiker.id,
            hike.id,
            SignUpStatus.WAITLISTED,
            LocalDateTime.now().minusHours(1)
        )
        signUpRepository.save(confirmed)
        signUpRepository.save(earliestWaitlist)
        currentUserProvider.userId = confirmedHiker.userId

        facade.cancelSignUp(CancelSignUpDto(confirmedHiker.id, hike.id))

        assertEquals(SignUpStatus.CANCELLED, confirmed.signUpStatus)
        assertEquals(SignUpStatus.CONFIRMED, earliestWaitlist.signUpStatus)
        assertEquals(waitingHiker.email, emailService.sentEmails.single().recipient)
        assertEquals(confirmed.id, eventEmitter.retrieveSignUpCancelledEvent()?.signUpId)
        assertEquals(earliestWaitlist.id, eventEmitter.retrieveSignUpConfirmedEvent()?.signUpId)
        assertEquals(HikeStatus.FULL, hike.hikeStatus)
    }

    @Test
    fun `cancelling full hike signup without waitlist reopens hike`() {
        val hiker = makeHiker("hiker-1", userId = "user-1")
        val hike = makeHike("hike-1", status = HikeStatus.FULL, capacity = 1)
        hikerRepository.save(hiker)
        hikeRepository.save(hike)
        signUpRepository.save(makeSignUp("confirmed-1", hiker.id, hike.id, SignUpStatus.CONFIRMED))
        currentUserProvider.userId = hiker.userId

        facade.cancelSignUp(CancelSignUpDto(hiker.id, hike.id))

        assertEquals(SignUpStatus.CANCELLED, signUpRepository.find("confirmed-1")?.signUpStatus)
        assertEquals(HikeStatus.OPEN, hike.hikeStatus)
        assertEquals(hike.id, eventEmitter.retrieveHikeReopenedEvent()?.hikeId)
    }

    @Test
    fun `cancelling signup after registration deadline is rejected without changing signup`() {
        val hiker = makeHiker("hiker-1", userId = "user-1")
        val hike = makeHike("hike-1", registrationDeadline = LocalDate.now().minusDays(1))
        hikerRepository.save(hiker)
        hikeRepository.save(hike)
        val signUp = makeSignUp("confirmed-1", hiker.id, hike.id, SignUpStatus.CONFIRMED)
        signUpRepository.save(signUp)
        currentUserProvider.userId = hiker.userId

        assertThrows(IllegalArgumentException::class.java) {
            facade.cancelSignUp(CancelSignUpDto(hiker.id, hike.id))
        }

        assertEquals(SignUpStatus.CONFIRMED, signUp.signUpStatus)
        assertTrue(emailService.sentEmails.isEmpty())
    }

    @Test
    fun `inactive membership cannot create signup`() {
        val hiker = makeHiker(
            "hiker-1",
            membershipStatus = MembershipStatus.SUSPENDED,
            userId = "user-1"
        )
        val hike = makeHike("hike-1")
        hikerRepository.save(hiker)
        hikeRepository.save(hike)
        currentUserProvider.userId = hiker.userId

        assertThrows(IllegalArgumentException::class.java) {
            facade.signUpForHike(SignUpForHikeDto(hiker.id, hike.id))
        }

        assertTrue(signUpRepository.findByHike(hike.id).isEmpty())
    }

    @Test
    fun `hiker cannot manage another hikers signup`() {
        val hiker = makeHiker("hiker-1", userId = "user-1")
        val hike = makeHike("hike-1")
        hikerRepository.save(hiker)
        hikeRepository.save(hike)
        currentUserProvider.userId = "another-user"

        assertThrows(IllegalArgumentException::class.java) {
            facade.signUpForHike(SignUpForHikeDto(hiker.id, hike.id))
        }

        assertTrue(signUpRepository.findByHike(hike.id).isEmpty())
    }

    private fun makeHiker(
        id: String,
        membershipStatus: MembershipStatus = MembershipStatus.ACTIVE,
        skillLevel: SkillLevel = SkillLevel.INTERMEDIATE,
        userId: String
    ) = Hiker(
        id = id,
        userId = userId,
        email = "$id@example.com",
        name = id,
        phoneNumber = "555-0100",
        homeAddress = "100 Main Street",
        birthDate = LocalDate.now().minusYears(25),
        liabilityWaiverAccepted = true,
        guardianName = null,
        organizerLevel = null,
        emergencyContact = EmergencyContact("Emergency Contact", "555-0101"),
        organizerCertification = null,
        skillLevel = skillLevel,
        membershipStatus = membershipStatus
    )

    private fun makeHike(
        id: String,
        status: HikeStatus = HikeStatus.OPEN,
        capacity: Int = 10,
        difficulty: Difficulty = Difficulty.MODERATE,
        registrationDeadline: LocalDate = LocalDate.now().plusDays(2)
    ) = Hike(
        id = id,
        title = id,
        description = "Test hike",
        trailId = "trail-1",
        organizerId = "organizer-1",
        startDateTime = LocalDateTime.now().plusDays(30),
        expectedDuration = Duration.ofHours(3),
        registrationDeadline = registrationDeadline,
        capacity = capacity,
        difficulty = difficulty,
        cancellationReason = null,
        hikeStatus = status
    )

    private fun makeSignUp(
        id: String,
        hikerId: String,
        hikeId: String,
        status: SignUpStatus,
        signedUpAt: LocalDateTime = LocalDateTime.now()
    ) = SignUp(id, hikerId, hikeId, signedUpAt, status)
}
