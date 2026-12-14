package seg3502.carhms.contracts.testStubs.factories

import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.domain.identity.entities.UserAccount
import seg3502.carhms.domain.identity.entities.Role
import seg3502.carhms.domain.identity.factories.UserAccountFactory
import java.util.UUID

class UserAccountFactoryStub : UserAccountFactory {
    override fun createUserAccount(hikerInfo: RegisterHikerDto): UserAccount {
        return UserAccount(
            id = UUID.randomUUID().toString(),
            email = hikerInfo.email,
            password = hikerInfo.password,
            role = Role.HIKER
        )
    }
}
