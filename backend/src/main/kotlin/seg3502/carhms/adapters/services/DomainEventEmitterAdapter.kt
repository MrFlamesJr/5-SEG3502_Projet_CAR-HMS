package seg3502.carhms.adapters.services

import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component
import seg3502.carhms.application.services.DomainEventEmitter
import seg3502.carhms.domain.common.DomainEvent

@Component
class DomainEventEmitterAdapter(
    private val publisher: ApplicationEventPublisher
) : DomainEventEmitter {
    override fun emit(event: DomainEvent) {
        publisher.publishEvent(event)
    }
}
