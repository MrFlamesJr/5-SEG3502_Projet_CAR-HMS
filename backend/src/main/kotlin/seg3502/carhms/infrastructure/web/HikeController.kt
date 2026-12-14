package seg3502.carhms.infrastructure.web

import org.springframework.format.annotation.DateTimeFormat
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import seg3502.carhms.application.dtos.queries.BrowseHikesDto
import seg3502.carhms.application.dtos.queries.BrowseHikesForHikerDto
import seg3502.carhms.application.dtos.queries.CancelHikeDto
import seg3502.carhms.application.dtos.queries.CreateHikeDto
import seg3502.carhms.application.dtos.queries.HikeDto
import seg3502.carhms.application.usecases.BrowseHikes
import seg3502.carhms.application.usecases.CancelHike
import seg3502.carhms.application.usecases.CreateHike
import seg3502.carhms.infrastructure.security.CarHmsUser
import java.time.LocalDate

@RestController
@RequestMapping("/api/hikes")
class HikeController(
    private val browseHikes: BrowseHikes,
    private val createHike: CreateHike,
    private val cancelHike: CancelHike
) {
    @GetMapping
    fun browse(
        @RequestParam(required = false) trailName: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate?,
        @RequestParam(required = false) difficulty: String?
    ): List<HikeDto> = browseHikes.browseHikes(BrowseHikesDto(trailName, date, difficulty))

    @GetMapping("/for-hiker")
    fun browseForHiker(@AuthenticationPrincipal user: CarHmsUser): List<HikeDto> =
        browseHikes.browseHikesForHiker(BrowseHikesForHikerDto(user.hikerId.orEmpty()))

    @PostMapping
    fun create(@AuthenticationPrincipal user: CarHmsUser, @RequestBody dto: CreateHikeDto): Map<String, String> =
        mapOf("id" to createHike.createHike(dto.copy(organizerId = user.hikerId.orEmpty())))

    @PostMapping("/cancel")
    fun cancel(@AuthenticationPrincipal user: CarHmsUser, @RequestBody dto: CancelHikeDto) {
        cancelHike.cancelHike(dto.copy(userId = user.userId))
    }
}
