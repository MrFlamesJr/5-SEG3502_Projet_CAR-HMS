package seg3502.carhms.domain.hikemanagement.facade

import seg3502.carhms.application.dtos.queries.BrowseHikesDto
import seg3502.carhms.application.dtos.queries.BrowseHikesForHikerDto
import seg3502.carhms.application.dtos.queries.CancelHikeDto
import seg3502.carhms.application.dtos.queries.CloseHikeDto
import seg3502.carhms.application.dtos.queries.CreateHikeDto
import seg3502.carhms.application.dtos.queries.HikeDto
import seg3502.carhms.application.dtos.queries.SendHikeReminderDto

interface HikeManagementFacade {
    fun createHike(hikeInfo: CreateHikeDto): String
    fun cancelHike(cancelInfo: CancelHikeDto)
    fun closeHike(closeInfo: CloseHikeDto)
    fun sendHikeReminder(reminderInfo: SendHikeReminderDto)
    fun browseHikes(searchInfo: BrowseHikesDto): List<HikeDto>
    fun browseHikesForHiker(hikerInfo: BrowseHikesForHikerDto): List<HikeDto>
}
