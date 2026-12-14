package seg3502.carhms.domain.hikeregistration.facade.implementation

import seg3502.carhms.application.dtos.queries.CancelSignUpDto
import seg3502.carhms.application.dtos.queries.SignUpDto
import seg3502.carhms.application.dtos.queries.SignUpForHikeDto
import seg3502.carhms.application.services.CurrentUserProvider
import seg3502.carhms.application.services.DomainEventEmitter
import seg3502.carhms.domain.hikemanagement.entities.HikeStatus
import seg3502.carhms.domain.hikemanagement.events.HikeFilled
import seg3502.carhms.domain.hikemanagement.events.HikeReopened
import seg3502.carhms.domain.hikemanagement.repositories.HikeRepository
import seg3502.carhms.domain.hikeregistration.entities.SignUpStatus
import seg3502.carhms.domain.hikeregistration.events.SignUpCancelled
import seg3502.carhms.domain.hikeregistration.events.SignUpConfirmed
import seg3502.carhms.domain.hikeregistration.events.SignUpCreated
import seg3502.carhms.domain.hikeregistration.facade.HikeRegistrationFacade
import seg3502.carhms.domain.hikeregistration.factories.SignUpFactory
import seg3502.carhms.domain.hikeregistration.repositories.SignUpRepository
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikers.entities.MembershipStatus
import seg3502.carhms.domain.hikers.repositories.HikerRepository
import seg3502.carhms.domain.notifications.facade.NotificationFacade
import java.time.LocalDate
import java.util.Date
import java.util.UUID

class HikeRegistrationFacadeImpl(
    private val signUpRepository: SignUpRepository,
    private val signUpFactory: SignUpFactory,
    private val hikeRepository: HikeRepository,
    private val hikerRepository: HikerRepository,
    private val notificationFacade: NotificationFacade,
    private val currentUserProvider: CurrentUserProvider,
    private val eventEmitter: DomainEventEmitter
) : HikeRegistrationFacade {
    // SkillLevel et Difficulty ont 4 niveaux dans le même ordre (BEGINNER et EASY, ..., EXPERT et VERY_DIFFICULT)
    override fun signUpForHike(signUpInfo: SignUpForHikeDto) {
        val hiker = hikerRepository.find(signUpInfo.hikerId)
            ?: throw IllegalArgumentException("Hiker does not exist.")
        val hike = hikeRepository.find(signUpInfo.hikeId)
            ?: throw IllegalArgumentException("Hike does not exist.")
        val signUps = signUpRepository.findByHike(hike.id)
        requireOwnHiker(hiker)
        require(hiker.membershipStatus == MembershipStatus.ACTIVE) { "Membership is not active." }
        require(hike.difficulty.ordinal <= hiker.skillLevel.ordinal + 1) { "Skill level is too low for this hike." }
        require(hike.hikeStatus == HikeStatus.OPEN || hike.hikeStatus == HikeStatus.FULL) {
            "Registration is closed."
        }
        require(LocalDate.now().isBefore(hike.registrationDeadline)) { "Registration deadline has passed." }
        require(signUps.none { it.hikerId == hiker.id && it.signUpStatus != SignUpStatus.CANCELLED }) {
            "Hiker is already signed up for this hike."
        }
        val confirmedCount = signUps.count { it.signUpStatus == SignUpStatus.CONFIRMED }
        if (confirmedCount < hike.capacity) {
            val signUp = signUpFactory.createSignUp(signUpInfo, SignUpStatus.CONFIRMED)
            signUpRepository.save(signUp)
            eventEmitter.emit(SignUpCreated(UUID.randomUUID(), Date(), signUp.id, hiker.id, hike.id))
            if (confirmedCount + 1 == hike.capacity) {
                hike.markAsFull()
                hikeRepository.save(hike)
                eventEmitter.emit(HikeFilled(UUID.randomUUID(), Date(), hike.id))
            }
            notificationFacade.sendConfirmationEmail(hiker.email)
        } else {
            val signUp = signUpFactory.createSignUp(signUpInfo, SignUpStatus.WAITLISTED)
            signUpRepository.save(signUp)
            eventEmitter.emit(SignUpCreated(UUID.randomUUID(), Date(), signUp.id, hiker.id, hike.id))
            val position = signUps.count { it.signUpStatus == SignUpStatus.WAITLISTED } + 1
            notificationFacade.sendWaitlistConfirmationEmail(hiker.email, position)
        }
    }

    override fun cancelSignUp(cancelInfo: CancelSignUpDto) {
        val hike = hikeRepository.find(cancelInfo.hikeId)
            ?: throw IllegalArgumentException("Hike does not exist.")
        val signUps = signUpRepository.findByHike(hike.id)
        val hiker = hikerRepository.find(cancelInfo.hikerId)
            ?: throw IllegalArgumentException("Hiker does not exist.")
        requireOwnHiker(hiker)
        val signUp = signUps.firstOrNull {
            it.hikerId == hiker.id && it.signUpStatus != SignUpStatus.CANCELLED
        } ?: throw IllegalArgumentException("Hiker has no signup to cancel.")
        require(LocalDate.now().isBefore(hike.registrationDeadline)) { "Registration deadline has passed." }
        val wasConfirmed = signUp.signUpStatus == SignUpStatus.CONFIRMED
        signUp.cancel()
        signUpRepository.save(signUp)
        eventEmitter.emit(SignUpCancelled(UUID.randomUUID(), Date(), signUp.id))
        if (wasConfirmed) {
            val firstWaitlisted = signUps
                .filter { it.signUpStatus == SignUpStatus.WAITLISTED }
                .minByOrNull { it.signedUpAt }
            if (firstWaitlisted != null) {
                firstWaitlisted.confirm()
                signUpRepository.save(firstWaitlisted)
                eventEmitter.emit(SignUpConfirmed(UUID.randomUUID(), Date(), firstWaitlisted.id))
                val promotedHiker = hikerRepository.find(firstWaitlisted.hikerId)
                if (promotedHiker != null) {
                    notificationFacade.sendConfirmationEmail(promotedHiker.email)
                }
            } else if (hike.hikeStatus == HikeStatus.FULL) {
                hike.reopen()
                hikeRepository.save(hike)
                eventEmitter.emit(HikeReopened(UUID.randomUUID(), Date(), hike.id))
            }
        }
    }

    override fun getSignUps(hikerId: String): List<SignUpDto> =
        signUpRepository.findByHiker(hikerId).map {
            SignUpDto(
                signUpId = it.id,
                hikeId = it.hikeId,
                hikeTitle = hikeRepository.find(it.hikeId)?.title,
                signedUpAt = it.signedUpAt,
                signUpStatus = it.signUpStatus.name
            )
        }

    // comme requireOwnHiker dans HikerFacadeImpl
    private fun requireOwnHiker(hiker: Hiker) {
        val userId = currentUserProvider.currentUserId()
            ?: throw IllegalArgumentException("Authentication is required.")
        require(userId == hiker.userId || userId == hiker.id) { "A hiker can only sign up or cancel for themselves." }
    }
}
