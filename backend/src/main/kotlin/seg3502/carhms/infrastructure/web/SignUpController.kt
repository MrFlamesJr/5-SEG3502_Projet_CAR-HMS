package seg3502.carhms.infrastructure.web

import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import seg3502.carhms.application.dtos.queries.CancelSignUpDto
import seg3502.carhms.application.dtos.queries.SignUpDto
import seg3502.carhms.application.dtos.queries.SignUpForHikeDto
import seg3502.carhms.application.usecases.CancelSignUp
import seg3502.carhms.application.usecases.SignUpForHike
import seg3502.carhms.infrastructure.security.CarHmsUser

@RestController
@RequestMapping("/api/signups")
class SignUpController(
    private val signUpForHike: SignUpForHike,
    private val cancelSignUp: CancelSignUp
) {
    @PostMapping
    fun signUp(@AuthenticationPrincipal user: CarHmsUser, @RequestBody dto: SignUpForHikeDto) {
        signUpForHike.signUpForHike(dto.copy(hikerId = user.hikerId.orEmpty()))
    }

    @PostMapping("/cancel")
    fun cancel(@AuthenticationPrincipal user: CarHmsUser, @RequestBody dto: CancelSignUpDto) {
        cancelSignUp.cancelSignUp(dto.copy(hikerId = user.hikerId.orEmpty()))
    }

    @GetMapping
    fun list(@AuthenticationPrincipal user: CarHmsUser): List<SignUpDto> =
        cancelSignUp.getSignUps(user.hikerId.orEmpty())
}
