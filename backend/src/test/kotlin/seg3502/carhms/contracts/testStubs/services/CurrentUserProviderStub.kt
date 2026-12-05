package seg3502.carhms.contracts.testStubs.services

import seg3502.carhms.application.services.CurrentUserProvider

class CurrentUserProviderStub : CurrentUserProvider {
    var userId: String? = null

    override fun currentUserId(): String? = userId
}
