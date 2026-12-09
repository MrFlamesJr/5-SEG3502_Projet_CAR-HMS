package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.SendHikeReminderDto
import seg3502.carhms.application.usecases.SendHikeReminder
import seg3502.carhms.domain.hikemanagement.facade.HikeManagementFacade

class SendHikeReminderImpl(
    private val hikeManagementFacade: HikeManagementFacade
) : SendHikeReminder {
    override fun sendHikeReminder(reminderInfo: SendHikeReminderDto) {
        hikeManagementFacade.sendHikeReminder(reminderInfo)
    }
}
