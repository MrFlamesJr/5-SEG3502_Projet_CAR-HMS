package seg3502.carhms.domain.weather.facade

import seg3502.carhms.domain.weather.entities.Forecast
import java.time.LocalDate

// TODO point 6 : une fonction par opération que les Impl appellent dans les diagrammes, comme AuctionFacade dans l'exemple
interface WeatherFacade {
    fun getForecast(startPoint: String, date: LocalDate): Forecast?
}
