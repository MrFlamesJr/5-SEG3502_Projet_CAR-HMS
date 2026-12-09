package seg3502.carhms.domain.hikemanagement.facade.implementation

import seg3502.carhms.application.dtos.queries.BrowseHikesDto
import seg3502.carhms.application.dtos.queries.BrowseHikesForHikerDto
import seg3502.carhms.application.dtos.queries.CancelHikeDto
import seg3502.carhms.application.dtos.queries.CloseHikeDto
import seg3502.carhms.application.dtos.queries.CreateHikeDto
import seg3502.carhms.application.dtos.queries.HikeDto
import seg3502.carhms.application.dtos.queries.SendHikeReminderDto
import seg3502.carhms.application.services.DomainEventEmitter
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.hikemanagement.entities.HikeStatus
import seg3502.carhms.domain.hikemanagement.events.HikeCancelled
import seg3502.carhms.domain.hikemanagement.events.HikeClosed
import seg3502.carhms.domain.hikemanagement.events.HikeCreated
import seg3502.carhms.domain.hikemanagement.facade.HikeManagementFacade
import seg3502.carhms.domain.hikemanagement.factories.HikeFactory
import seg3502.carhms.domain.hikemanagement.repositories.HikeRepository
import seg3502.carhms.domain.hikeregistration.entities.SignUpStatus
import seg3502.carhms.domain.hikeregistration.events.SignUpCancelled
import seg3502.carhms.domain.hikeregistration.repositories.SignUpRepository
import seg3502.carhms.domain.hikers.repositories.HikerRepository
import seg3502.carhms.domain.identity.facade.IdentityFacade
import seg3502.carhms.domain.notifications.facade.NotificationFacade
import seg3502.carhms.domain.trails.entities.Season
import seg3502.carhms.domain.trails.repositories.TrailRepository
import seg3502.carhms.domain.weather.facade.WeatherFacade
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Date
import java.util.UUID

class HikeManagementFacadeImpl(
    private val hikeRepository: HikeRepository,
    private val hikeFactory: HikeFactory,
    private val trailRepository: TrailRepository,
    private val hikerRepository: HikerRepository,
    private val signUpRepository: SignUpRepository,
    private val identityFacade: IdentityFacade,
    private val notificationFacade: NotificationFacade,
    private val weatherFacade: WeatherFacade,
    private val eventEmitter: DomainEventEmitter
) : HikeManagementFacade {
    override fun createHike(hikeInfo: CreateHikeDto): String {
        require(hikeInfo.title.isNotBlank()) { "Title is required." }
        require(hikeInfo.description.isNotBlank()) { "Description is required." }
        val trail = trailRepository.findByName(hikeInfo.trailName)
            ?: throw IllegalArgumentException("Trail is not an NCC trail.")
        require(trail.hikingAllowed) { "Hiking is not allowed on this trail." }
        val organizer = hikerRepository.find(hikeInfo.organizerId)
            ?: throw IllegalArgumentException("Organizer does not exist.")
        val certification = organizer.organizerCertification
            ?: throw IllegalArgumentException("Hiker is not an organizer.")
        val hikeDate = hikeInfo.startDateTime.toLocalDate()
        require(isInSeason(trail.season, hikeDate)) { "Hike date is outside the trail season." }
        require(!hikeInfo.registrationDeadline.isBefore(hikeDate.minusWeeks(2))) {
            "Registration deadline is more than two weeks before the hike."
        }
        require(!certification.expirationDate.isBefore(hikeDate)) { "Certification expires before the hike." }
        val organizerLevel = organizer.organizerLevel
        require(organizerLevel != null && organizerLevel >= trail.difficulty) {
            "Organizer level is below the trail difficulty."
        }
        val hike = hikeFactory.createHike(hikeInfo, trail.id, trail.difficulty, organizer.userId)
        hikeRepository.save(hike)
        eventEmitter.emit(HikeCreated(UUID.randomUUID(), Date(), hike.id))
        return hike.id
    }

    override fun cancelHike(cancelInfo: CancelHikeDto) {
        val hike = requireHike(cancelInfo.hikeId)
        val organizer = hikerRepository.find(hike.organizerId)
        require(organizer?.userId == cancelInfo.userId || identityFacade.isAdministrator(cancelInfo.userId)) {
            "Only the organizer or an administrator can cancel the hike."
        }
        require(cancelInfo.reason.isNotBlank()) { "A reason is required." }
        require(hike.hikeStatus != HikeStatus.CANCELLED) { "Hike is already cancelled." }
        require(LocalDateTime.now().isBefore(hike.startDateTime)) { "Hike has already started." }
        hike.cancel(cancelInfo.reason, cancelInfo.userId)
        hikeRepository.save(hike)
        eventEmitter.emit(HikeCancelled(UUID.randomUUID(), Date(), hike.id))
        val signUps = signUpRepository.findByHike(hike.id).filter { it.signUpStatus != SignUpStatus.CANCELLED }
        for (signUp in signUps) {
            signUp.cancel()
            signUpRepository.save(signUp)
            eventEmitter.emit(SignUpCancelled(UUID.randomUUID(), Date(), signUp.id))
            val hiker = hikerRepository.find(signUp.hikerId)
            if (hiker != null) {
                notificationFacade.sendCancellationEmail(hiker.email, cancelInfo.reason)
            }
        }
    }

    override fun closeHike(closeInfo: CloseHikeDto) {
        val hike = requireHike(closeInfo.hikeId)
        require(hike.hikeStatus == HikeStatus.OPEN || hike.hikeStatus == HikeStatus.FULL) {
            "Hike is not open or full."
        }
        require(!LocalDate.now().isBefore(hike.registrationDeadline)) { "Registration deadline is not reached." }
        hike.close()
        hikeRepository.save(hike)
        eventEmitter.emit(HikeClosed(UUID.randomUUID(), Date(), hike.id))
    }

    override fun sendHikeReminder(reminderInfo: SendHikeReminderDto) {
        val hike = requireHike(reminderInfo.hikeId)
        val hikeDate = hike.startDateTime.toLocalDate()
        require(hikeDate == LocalDate.now().plusDays(1)) { "Hike is not tomorrow." }
        require(hike.hikeStatus != HikeStatus.CANCELLED) { "Hike is cancelled." }
        val trail = trailRepository.find(hike.trailId) ?: throw IllegalArgumentException("Trail does not exist.")
        val forecast = weatherFacade.getForecast(trail.startPoint, hikeDate)
        val weatherWarning = forecast != null && forecast.rainOrSnow
        val signUps = signUpRepository.findByHike(hike.id).filter { it.signUpStatus == SignUpStatus.CONFIRMED }
        for (signUp in signUps) {
            val hiker = hikerRepository.find(signUp.hikerId)
            if (hiker != null) {
                notificationFacade.sendReminderEmail(hiker.email, hike, trail, weatherWarning)
            }
        }
    }

    override fun browseHikes(searchInfo: BrowseHikesDto): List<HikeDto> {
        var hikes = openOrFullHikes()
        if (searchInfo.trailName != null) {
            val trail = trailRepository.findByName(searchInfo.trailName)
            hikes = hikes.filter { it.trailId == trail?.id }
        }
        if (searchInfo.date != null) {
            hikes = hikes.filter { it.startDateTime.toLocalDate() == searchInfo.date }
        }
        if (searchInfo.difficulty != null) {
            hikes = hikes.filter { it.difficulty.name.equals(searchInfo.difficulty, ignoreCase = true) }
        }
        return hikes.sortedBy { it.startDateTime }.map { toHikeDto(it) }
    }

    // SkillLevel et Difficulty ont 4 niveaux dans le même ordre (BEGINNER et EASY, ..., EXPERT et VERY_DIFFICULT)
    override fun browseHikesForHiker(hikerInfo: BrowseHikesForHikerDto): List<HikeDto> {
        val hiker = hikerRepository.find(hikerInfo.hikerId) ?: throw IllegalArgumentException("Hiker does not exist.")
        return openOrFullHikes()
            .filter { it.difficulty.ordinal <= hiker.skillLevel.ordinal + 1 }
            .sortedBy { it.startDateTime }
            .map { toHikeDto(it) }
    }

    // places restantes = capacité moins inscriptions confirmées (L1, cas 11, étape 3)
    private fun toHikeDto(hike: Hike): HikeDto {
        val trail = trailRepository.find(hike.trailId)
        val organizer = hikerRepository.find(hike.organizerId)
        val confirmedCount = signUpRepository.findByHike(hike.id).count { it.signUpStatus == SignUpStatus.CONFIRMED }
        return HikeDto(
            hikeId = hike.id,
            title = hike.title,
            description = hike.description,
            trailName = trail?.name,
            difficulty = hike.difficulty.name,
            startDateTime = hike.startDateTime,
            expectedDuration = hike.expectedDuration,
            registrationDeadline = hike.registrationDeadline,
            organizerName = organizer?.name,
            remainingPlaces = hike.capacity - confirmedCount
        )
    }

    private fun requireHike(hikeId: String): Hike =
        hikeRepository.find(hikeId) ?: throw IllegalArgumentException("Hike does not exist.")

    private fun openOrFullHikes(): List<Hike> = hikeRepository.findAll().filter {
        it.hikeStatus == HikeStatus.OPEN || it.hikeStatus == HikeStatus.FULL
    }

    // hiver = décembre à mars, été = avril à novembre
    private fun isInSeason(season: Season, date: LocalDate): Boolean {
        val winter = date.monthValue == 12 || date.monthValue <= 3
        return when (season) {
            Season.ALL_YEAR -> true
            Season.WINTER -> winter
            Season.SUMMER -> !winter
        }
    }
}
