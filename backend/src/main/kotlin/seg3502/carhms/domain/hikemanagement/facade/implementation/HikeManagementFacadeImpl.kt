package seg3502.carhms.domain.hikemanagement.facade.implementation

import seg3502.carhms.application.dtos.queries.BrowseHikesDto
import seg3502.carhms.application.dtos.queries.BrowseHikesForHikerDto
import seg3502.carhms.application.dtos.queries.CancelHikeDto
import seg3502.carhms.application.dtos.queries.CloseHikeDto
import seg3502.carhms.application.dtos.queries.CreateHikeDto
import seg3502.carhms.application.services.CurrentUserProvider
import seg3502.carhms.application.services.DomainEventEmitter
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikers.repositories.HikerRepository
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.hikemanagement.entities.HikeStatus
import seg3502.carhms.domain.hikemanagement.events.HikeCancelled
import seg3502.carhms.domain.hikemanagement.events.HikeClosed
import seg3502.carhms.domain.hikemanagement.events.HikeCreated
import seg3502.carhms.domain.hikemanagement.factories.HikeFactory
import seg3502.carhms.domain.hikemanagement.repositories.HikeRepository
import seg3502.carhms.domain.hikeregistration.entities.SignUpStatus
import seg3502.carhms.domain.hikeregistration.events.SignUpCancelled
import seg3502.carhms.domain.hikeregistration.repositories.SignUpRepository
import seg3502.carhms.domain.identity.facade.IdentityFacade
import seg3502.carhms.domain.notifications.facade.NotificationFacade
import seg3502.carhms.domain.trails.entities.Season
import seg3502.carhms.domain.trails.entities.Difficulty
import seg3502.carhms.domain.trails.facade.TrailFacade
import seg3502.carhms.domain.hikemanagement.facade.HikeManagementFacade
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.Date
import java.util.UUID

// TODO point 6 : implémenter les opérations de la façade
// repositories, factories et eventEmitter en private var dans le constructeur, comme AuctionFacadeImpl dans l'exemple
// les règles et vérifications des features se font ici (pas de service du domaine)
class HikeManagementFacadeImpl(
    private val hikeRepository: HikeRepository,
    private val hikeFactory: HikeFactory,
    private val trailFacade: TrailFacade,
    private val hikerRepository: HikerRepository,
    private val signUpRepository: SignUpRepository,
    private val identityFacade: IdentityFacade,
    private val currentUserProvider: CurrentUserProvider,
    private val eventEmitter: DomainEventEmitter,
    private val notificationFacade: NotificationFacade
) : HikeManagementFacade {
    override fun createHike(hikeInfo: CreateHikeDto): String {
        require(hikeInfo.title.isNotBlank()) { "Hike title is required." }
        require(hikeInfo.description.isNotBlank()) { "Hike description is required." }
        require(hikeInfo.capacity > 0) { "Hike capacity must be positive." }
        require(!hikeInfo.expectedDuration.isZero && !hikeInfo.expectedDuration.isNegative) {
            "Hike duration must be positive."
        }
        require(hikeInfo.startDateTime.isAfter(LocalDateTime.now())) { "Hike date must be in the future." }
        require(!hikeInfo.registrationDeadline.isBefore(LocalDate.now())) {
            "Registration deadline cannot be in the past."
        }
        val daysBetweenDeadlineAndHike = ChronoUnit.DAYS.between(
            hikeInfo.registrationDeadline,
            hikeInfo.startDateTime.toLocalDate()
        )
        require(daysBetweenDeadlineAndHike in 0L..14L) {
            "Registration deadline must be within two weeks of the hike."
        }

        val trail = trailFacade.findTrailByName(hikeInfo.trailName)
            ?: throw IllegalArgumentException("Trail is not in the NCC data.")
        require(trail.hikingAllowed) { "Hiking is not permitted on this trail." }
        require(isInSeason(trail.season, hikeInfo.startDateTime.toLocalDate())) {
            "Hike date is outside the trail season."
        }

        val organizer = hikerRepository.find(hikeInfo.organizerId)
            ?: throw IllegalArgumentException("Organizer does not exist.")
        val actorId = currentUserProvider.currentUserId()
            ?: throw IllegalArgumentException("Authentication is required.")
        require(actorId == organizer.id || actorId == organizer.userId) {
            "Only the organizer can create a hike for their account."
        }
        val certification = organizer.organizerCertification
            ?: throw IllegalArgumentException("Organizer certification is required.")
        require(certification.expirationDate >= hikeInfo.startDateTime.toLocalDate()) {
            "Organizer certification expires before the hike."
        }
        val organizerLevel = organizer.organizerLevel
            ?: throw IllegalArgumentException("Organizer level is required.")
        require(organizerLevel.ordinal >= trail.difficulty.ordinal) {
            "Organizer level is below the trail difficulty."
        }

        val hike = hikeFactory.createHike(hikeInfo, trail.id, trail.difficulty)
        hikeRepository.save(hike)
        eventEmitter.emit(HikeCreated(UUID.randomUUID(), Date(), hike.id))
        return hike.id
    }

    override fun cancelHike(cancelInfo: CancelHikeDto) {
        require(cancelInfo.reason.isNotBlank()) { "A cancellation reason is required." }
        val hike = requireHike(cancelInfo.hikeId)
        require(hike.hikeStatus == HikeStatus.OPEN || hike.hikeStatus == HikeStatus.FULL) {
            "Only an open hike can be cancelled."
        }
        require(hike.startDateTime.isAfter(LocalDateTime.now())) { "A started hike cannot be cancelled." }

        val actorId = currentUserProvider.currentUserId() ?: cancelInfo.userId
        require(actorId == cancelInfo.userId) { "The authenticated user does not match the request." }
        val organizer = hikerRepository.find(hike.organizerId)
        val isOrganizer = actorId == hike.organizerId || actorId == organizer?.userId
        require(isOrganizer || identityFacade.isAdministrator(actorId)) {
            "Only the organizer or an administrator can cancel this hike."
        }

        hike.cancel(cancelInfo.reason, actorId)
        hikeRepository.save(hike)
        eventEmitter.emit(HikeCancelled(UUID.randomUUID(), Date(), hike.id))

        signUpRepository.findByHike(hike.id)
            .filter { it.signUpStatus != SignUpStatus.CANCELLED }
            .forEach { signUp ->
                signUp.cancel()
                signUpRepository.save(signUp)
                eventEmitter.emit(SignUpCancelled(UUID.randomUUID(), Date(), signUp.id))
                val hiker = hikerRepository.find(signUp.hikerId)
                    ?: throw IllegalStateException("Hiker for signup ${signUp.id} does not exist.")
                notificationFacade.sendHikeCancellationEmail(hiker, hike, cancelInfo.reason)
            }
    }

    override fun closeHike(closeInfo: CloseHikeDto) {
        val hike = requireHike(closeInfo.hikeId)
        if ((hike.hikeStatus == HikeStatus.OPEN || hike.hikeStatus == HikeStatus.FULL) &&
            !LocalDate.now().isBefore(hike.registrationDeadline)
        ) {
            hike.close()
            hikeRepository.save(hike)
            eventEmitter.emit(HikeClosed(UUID.randomUUID(), Date(), hike.id))
        }
    }

    override fun browseHikes(searchInfo: BrowseHikesDto): List<String> {
        val trailId = searchInfo.trailName?.let { name ->
            trailFacade.findTrailByName(name)?.id ?: return emptyList()
        }
        val difficulty = searchInfo.difficulty?.let { value ->
            Difficulty.values().firstOrNull { it.name.equals(value, ignoreCase = true) }
                ?: throw IllegalArgumentException("Difficulty is invalid.")
        }
        return hikeRepository.findAll()
            .asSequence()
            .filter { it.hikeStatus == HikeStatus.OPEN || it.hikeStatus == HikeStatus.FULL }
            .filter { trailId == null || it.trailId == trailId }
            .filter { searchInfo.date == null || it.startDateTime.toLocalDate() == searchInfo.date }
            .filter { difficulty == null || it.difficulty == difficulty }
            .sortedBy { it.startDateTime }
            .map { it.id }
            .toList()
    }

    override fun browseHikesForHiker(hikerInfo: BrowseHikesForHikerDto): List<String> {
        val hiker = hikerRepository.find(hikerInfo.hikerId)
            ?: throw IllegalArgumentException("Hiker does not exist.")
        return hikeRepository.findAll()
            .asSequence()
            .filter { it.hikeStatus == HikeStatus.OPEN || it.hikeStatus == HikeStatus.FULL }
            .filter { it.difficulty.ordinal <= hiker.skillLevel.ordinal + 1 }
            .sortedBy { it.startDateTime }
            .map { it.id }
            .toList()
    }

    override fun findHike(hikeId: String): Hike? = hikeRepository.find(hikeId)

    override fun findConfirmedHikersForHike(hikeId: String): List<Hiker> {
        requireHike(hikeId)
        return signUpRepository.findByHike(hikeId)
            .filter { it.signUpStatus == SignUpStatus.CONFIRMED }
            .map { signUp ->
                hikerRepository.find(signUp.hikerId)
                    ?: throw IllegalStateException("Hiker for signup ${signUp.id} does not exist.")
            }
    }

    private fun requireHike(hikeId: String): Hike =
        hikeRepository.find(hikeId) ?: throw IllegalArgumentException("Hike does not exist.")

    private fun isInSeason(season: Season, date: LocalDate): Boolean =
        when (season) {
            Season.ALL_YEAR -> true
            Season.SUMMER -> date.monthValue in 5..10
            Season.WINTER -> date.monthValue in setOf(11, 12, 1, 2, 3, 4)
        }
}
