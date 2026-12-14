package seg3502.carhms.adapters.services

import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import seg3502.carhms.application.services.CurrentUserProvider
import seg3502.carhms.infrastructure.security.CarHmsUser

@Component
class CurrentUserProviderAdapter : CurrentUserProvider {
    override fun currentUserId(): String? =
        (SecurityContextHolder.getContext().authentication?.principal as? CarHmsUser)?.userId
}
