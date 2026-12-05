package seg3502.carhms.application.services

interface CurrentUserProvider {
    fun currentUserId(): String?
}
