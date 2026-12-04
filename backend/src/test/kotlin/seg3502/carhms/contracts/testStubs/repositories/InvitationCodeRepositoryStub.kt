package seg3502.carhms.contracts.testStubs.repositories

import seg3502.carhms.domain.hikers.entities.InvitationCode
import seg3502.carhms.domain.hikers.repositories.InvitationCodeRepository

class InvitationCodeRepositoryStub : InvitationCodeRepository {
    private val invitationCodes: MutableMap<String, InvitationCode> = HashMap()

    override fun save(invitationCode: InvitationCode): InvitationCode {
        invitationCodes[invitationCode.code] = invitationCode
        return invitationCode
    }

    override fun find(code: String): InvitationCode? = invitationCodes[code]
}
