package seg3502.carhms.infrastructure

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableScheduling
import seg3502.carhms.application.services.CurrentUserProvider
import seg3502.carhms.application.services.DomainEventEmitter
import seg3502.carhms.application.services.EmailService
import seg3502.carhms.application.services.WeatherService
import seg3502.carhms.application.usecases.BrowseHikes
import seg3502.carhms.application.usecases.CancelHike
import seg3502.carhms.application.usecases.CancelSignUp
import seg3502.carhms.application.usecases.CloseHike
import seg3502.carhms.application.usecases.CreateHike
import seg3502.carhms.application.usecases.GenerateTrailUsageReport
import seg3502.carhms.application.usecases.RegisterHiker
import seg3502.carhms.application.usecases.SendHikeReminder
import seg3502.carhms.application.usecases.SignUpForHike
import seg3502.carhms.application.usecases.UpdateHiker
import seg3502.carhms.application.usecases.implementation.BrowseHikesImpl
import seg3502.carhms.application.usecases.implementation.CancelHikeImpl
import seg3502.carhms.application.usecases.implementation.CancelSignUpImpl
import seg3502.carhms.application.usecases.implementation.CloseHikeImpl
import seg3502.carhms.application.usecases.implementation.CreateHikeImpl
import seg3502.carhms.application.usecases.implementation.GenerateTrailUsageReportImpl
import seg3502.carhms.application.usecases.implementation.RegisterHikerImpl
import seg3502.carhms.application.usecases.implementation.SendHikeReminderImpl
import seg3502.carhms.application.usecases.implementation.SignUpForHikeImpl
import seg3502.carhms.application.usecases.implementation.UpdateHikerImpl
import seg3502.carhms.domain.hikemanagement.facade.HikeManagementFacade
import seg3502.carhms.domain.hikemanagement.facade.implementation.HikeManagementFacadeImpl
import seg3502.carhms.domain.hikemanagement.factories.HikeFactory
import seg3502.carhms.domain.hikemanagement.repositories.HikeRepository
import seg3502.carhms.domain.hikeregistration.facade.HikeRegistrationFacade
import seg3502.carhms.domain.hikeregistration.facade.implementation.HikeRegistrationFacadeImpl
import seg3502.carhms.domain.hikeregistration.factories.SignUpFactory
import seg3502.carhms.domain.hikeregistration.repositories.SignUpRepository
import seg3502.carhms.domain.hikers.facade.HikerFacade
import seg3502.carhms.domain.hikers.facade.implementation.HikerFacadeImpl
import seg3502.carhms.domain.hikers.factories.HikerFactory
import seg3502.carhms.domain.hikers.repositories.HikerRepository
import seg3502.carhms.domain.hikers.repositories.InvitationCodeRepository
import seg3502.carhms.domain.identity.facade.IdentityFacade
import seg3502.carhms.domain.identity.facade.implementation.IdentityFacadeImpl
import seg3502.carhms.domain.identity.factories.UserAccountFactory
import seg3502.carhms.domain.identity.repositories.UserAccountRepository
import seg3502.carhms.domain.notifications.facade.NotificationFacade
import seg3502.carhms.domain.notifications.facade.implementation.NotificationFacadeImpl
import seg3502.carhms.domain.trails.facade.TrailFacade
import seg3502.carhms.domain.trails.facade.implementation.TrailFacadeImpl
import seg3502.carhms.domain.trails.repositories.TrailRepository
import seg3502.carhms.domain.weather.facade.WeatherFacade
import seg3502.carhms.domain.weather.facade.implementation.WeatherFacadeImpl

@Configuration
@EnableScheduling
class BeansConfig {
    // façades
    @Bean
    fun identityFacade(
        userAccountRepository: UserAccountRepository,
        userAccountFactory: UserAccountFactory,
        eventEmitter: DomainEventEmitter
    ): IdentityFacade = IdentityFacadeImpl(userAccountRepository, userAccountFactory, eventEmitter)

    @Bean
    fun notificationFacade(emailService: EmailService): NotificationFacade = NotificationFacadeImpl(emailService)

    @Bean
    fun weatherFacade(weatherService: WeatherService): WeatherFacade = WeatherFacadeImpl(weatherService)

    @Bean
    fun trailFacade(
        trailRepository: TrailRepository,
        hikeRepository: HikeRepository,
        signUpRepository: SignUpRepository
    ): TrailFacade = TrailFacadeImpl(trailRepository, hikeRepository, signUpRepository)

    @Bean
    fun hikerFacade(
        hikerRepository: HikerRepository,
        invitationCodeRepository: InvitationCodeRepository,
        hikerFactory: HikerFactory,
        identityFacade: IdentityFacade,
        currentUserProvider: CurrentUserProvider,
        eventEmitter: DomainEventEmitter
    ): HikerFacade = HikerFacadeImpl(
        hikerRepository, invitationCodeRepository, hikerFactory, identityFacade, currentUserProvider, eventEmitter
    )

    @Bean
    fun hikeManagementFacade(
        hikeRepository: HikeRepository,
        hikeFactory: HikeFactory,
        trailRepository: TrailRepository,
        hikerRepository: HikerRepository,
        signUpRepository: SignUpRepository,
        identityFacade: IdentityFacade,
        notificationFacade: NotificationFacade,
        weatherFacade: WeatherFacade,
        eventEmitter: DomainEventEmitter
    ): HikeManagementFacade = HikeManagementFacadeImpl(
        hikeRepository, hikeFactory, trailRepository, hikerRepository, signUpRepository,
        identityFacade, notificationFacade, weatherFacade, eventEmitter
    )

    @Bean
    fun hikeRegistrationFacade(
        signUpRepository: SignUpRepository,
        signUpFactory: SignUpFactory,
        hikeRepository: HikeRepository,
        hikerRepository: HikerRepository,
        notificationFacade: NotificationFacade,
        currentUserProvider: CurrentUserProvider,
        eventEmitter: DomainEventEmitter
    ): HikeRegistrationFacade = HikeRegistrationFacadeImpl(
        signUpRepository, signUpFactory, hikeRepository, hikerRepository,
        notificationFacade, currentUserProvider, eventEmitter
    )

    // cas d'utilisation
    @Bean
    fun browseHikes(hikeManagementFacade: HikeManagementFacade): BrowseHikes = BrowseHikesImpl(hikeManagementFacade)

    @Bean
    fun cancelHike(hikeManagementFacade: HikeManagementFacade): CancelHike = CancelHikeImpl(hikeManagementFacade)

    @Bean
    fun cancelSignUp(hikeRegistrationFacade: HikeRegistrationFacade): CancelSignUp =
        CancelSignUpImpl(hikeRegistrationFacade)

    @Bean
    fun closeHike(hikeManagementFacade: HikeManagementFacade): CloseHike = CloseHikeImpl(hikeManagementFacade)

    @Bean
    fun createHike(hikeManagementFacade: HikeManagementFacade): CreateHike = CreateHikeImpl(hikeManagementFacade)

    @Bean
    fun registerHiker(hikerFacade: HikerFacade): RegisterHiker = RegisterHikerImpl(hikerFacade)

    @Bean
    fun sendHikeReminder(hikeManagementFacade: HikeManagementFacade): SendHikeReminder =
        SendHikeReminderImpl(hikeManagementFacade)

    @Bean
    fun signUpForHike(hikeRegistrationFacade: HikeRegistrationFacade): SignUpForHike =
        SignUpForHikeImpl(hikeRegistrationFacade)

    @Bean
    fun updateHiker(hikerFacade: HikerFacade): UpdateHiker = UpdateHikerImpl(hikerFacade)

    @Bean
    fun generateTrailUsageReport(trailFacade: TrailFacade): GenerateTrailUsageReport =
        GenerateTrailUsageReportImpl(trailFacade)
}
