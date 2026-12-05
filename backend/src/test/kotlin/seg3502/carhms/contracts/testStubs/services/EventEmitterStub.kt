package seg3502.carhms.contracts.testStubs.services

import seg3502.carhms.application.services.DomainEventEmitter
import seg3502.carhms.domain.common.DomainEvent
import seg3502.carhms.domain.hikers.events.HikerCreated
import seg3502.carhms.domain.hikers.events.HikerUpdated
import seg3502.carhms.domain.hikers.events.InvitationCodeUsed
import seg3502.carhms.domain.hikers.events.MembershipStatusUpdated
import seg3502.carhms.domain.hikers.events.OrganizerCertificationRecorded
import seg3502.carhms.domain.hikemanagement.events.HikeCancelled
import seg3502.carhms.domain.hikemanagement.events.HikeClosed
import seg3502.carhms.domain.hikemanagement.events.HikeCreated
import seg3502.carhms.domain.hikemanagement.events.HikeFilled
import seg3502.carhms.domain.hikemanagement.events.HikeReopened
import seg3502.carhms.domain.hikeregistration.events.SignUpCancelled
import seg3502.carhms.domain.hikeregistration.events.SignUpConfirmed
import seg3502.carhms.domain.hikeregistration.events.SignUpCreated
import seg3502.carhms.domain.identity.events.UserAccountCreated

// TODO point 6 : ajouter une fonction pour retrouver chaque événement émis
class EventEmitterStub : DomainEventEmitter {
    private val emitted: MutableList<DomainEvent> = ArrayList()

    override fun emit(event: DomainEvent) {
        emitted.add(event)
    }

    fun retrieveHikerCreatedEvent(): HikerCreated? = emitted.filterIsInstance<HikerCreated>().lastOrNull()
    fun retrieveHikerUpdatedEvent(): HikerUpdated? = emitted.filterIsInstance<HikerUpdated>().lastOrNull()
    fun retrieveInvitationCodeUsedEvent(): InvitationCodeUsed? =
        emitted.filterIsInstance<InvitationCodeUsed>().lastOrNull()
    fun retrieveMembershipStatusUpdatedEvent(): MembershipStatusUpdated? =
        emitted.filterIsInstance<MembershipStatusUpdated>().lastOrNull()
    fun retrieveOrganizerCertificationRecordedEvent(): OrganizerCertificationRecorded? =
        emitted.filterIsInstance<OrganizerCertificationRecorded>().lastOrNull()
    fun retrieveUserAccountCreatedEvent(): UserAccountCreated? =
        emitted.filterIsInstance<UserAccountCreated>().lastOrNull()
    fun retrieveSignUpCreatedEvent(): SignUpCreated? = emitted.filterIsInstance<SignUpCreated>().lastOrNull()
    fun retrieveSignUpConfirmedEvent(): SignUpConfirmed? =
        emitted.filterIsInstance<SignUpConfirmed>().lastOrNull()
    fun retrieveSignUpCancelledEvent(): SignUpCancelled? =
        emitted.filterIsInstance<SignUpCancelled>().lastOrNull()
    fun retrieveHikeCreatedEvent(): HikeCreated? = emitted.filterIsInstance<HikeCreated>().lastOrNull()
    fun retrieveHikeFilledEvent(): HikeFilled? = emitted.filterIsInstance<HikeFilled>().lastOrNull()
    fun retrieveHikeReopenedEvent(): HikeReopened? = emitted.filterIsInstance<HikeReopened>().lastOrNull()
    fun retrieveHikeClosedEvent(): HikeClosed? = emitted.filterIsInstance<HikeClosed>().lastOrNull()
    fun retrieveHikeCancelledEvent(): HikeCancelled? =
        emitted.filterIsInstance<HikeCancelled>().lastOrNull()
}
