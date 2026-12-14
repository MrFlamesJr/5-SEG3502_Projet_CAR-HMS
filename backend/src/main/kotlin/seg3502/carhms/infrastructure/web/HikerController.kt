package seg3502.carhms.infrastructure.web

import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import seg3502.carhms.application.dtos.queries.HikerDto
import seg3502.carhms.application.dtos.queries.RecordOrganizerCertificationDto
import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.application.dtos.queries.UpdateHikerInformationDto
import seg3502.carhms.application.dtos.queries.UpdateMembershipStatusDto
import seg3502.carhms.application.usecases.RegisterHiker
import seg3502.carhms.application.usecases.UpdateHiker
import seg3502.carhms.infrastructure.security.CarHmsUser

@RestController
@RequestMapping("/api/hikers")
class HikerController(
    private val registerHiker: RegisterHiker,
    private val updateHiker: UpdateHiker
) {
    @PostMapping
    fun register(@RequestBody dto: RegisterHikerDto): Map<String, String> =
        mapOf("id" to registerHiker.registerHiker(dto))

    @GetMapping("/me")
    fun getMe(@AuthenticationPrincipal user: CarHmsUser): HikerDto = updateHiker.getHiker(user.hikerId.orEmpty())

    @PutMapping("/me")
    fun updateMe(@AuthenticationPrincipal user: CarHmsUser, @RequestBody dto: UpdateHikerInformationDto) {
        updateHiker.updateHikerInformation(dto.copy(hikerId = user.hikerId.orEmpty()))
    }

    @GetMapping
    fun list(): List<HikerDto> = updateHiker.getHikers()

    @PutMapping("/membership")
    fun updateMembership(@RequestBody dto: UpdateMembershipStatusDto) {
        updateHiker.updateMembershipStatus(dto)
    }

    @PutMapping("/certification")
    fun recordCertification(@RequestBody dto: RecordOrganizerCertificationDto) {
        updateHiker.recordOrganizerCertification(dto)
    }
}
