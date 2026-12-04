package seg3502.carhms.contracts.testStubs.services

import seg3502.carhms.application.services.DomainEventEmitter
import seg3502.carhms.domain.common.DomainEvent

// TODO point 6 : ajouter une fonction pour retrouver chaque événement émis
class EventEmitterStub : DomainEventEmitter {
    private val emitted: MutableList<DomainEvent> = ArrayList()

    override fun emit(event: DomainEvent) {
        emitted.add(event)
    }
}
