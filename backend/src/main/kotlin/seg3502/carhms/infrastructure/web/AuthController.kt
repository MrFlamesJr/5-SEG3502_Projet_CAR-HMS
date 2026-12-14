package seg3502.carhms.infrastructure.web

import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import seg3502.carhms.infrastructure.security.CarHmsUser

@RestController
class AuthController {
    @GetMapping("/api/me")
    fun me(@AuthenticationPrincipal user: CarHmsUser): Map<String, String?> = mapOf(
        "userId" to user.userId,
        "hikerId" to user.hikerId,
        "role" to user.authorities.first().authority!!.removePrefix("ROLE_")
    )
}
