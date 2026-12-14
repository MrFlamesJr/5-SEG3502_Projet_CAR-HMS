package seg3502.carhms.adapters.factories

import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.domain.identity.entities.UserAccount
import seg3502.carhms.domain.identity.entities.Role
import seg3502.carhms.domain.identity.factories.UserAccountFactory
import java.util.UUID

@Component
class UserAccountDtoFactory(
    private val passwordEncoder: PasswordEncoder
) : UserAccountFactory {
    override fun createUserAccount(hikerInfo: RegisterHikerDto): UserAccount {
        return UserAccount(
            id = UUID.randomUUID().toString(),
            email = hikerInfo.email,
            password = passwordEncoder.encode(hikerInfo.password)!!,
            role = Role.HIKER
        )
    }
}
