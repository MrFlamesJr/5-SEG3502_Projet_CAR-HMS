package seg3502.carhms.application.services

import seg3502.carhms.domain.common.DomainEvent

interface DomainEventEmitter {
    fun emit(event: DomainEvent)
}
