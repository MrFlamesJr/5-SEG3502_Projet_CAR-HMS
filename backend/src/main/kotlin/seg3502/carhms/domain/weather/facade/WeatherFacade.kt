package seg3502.carhms.domain.weather.facade

import seg3502.carhms.domain.weather.entities.Forecast
import java.time.LocalDate

interface WeatherFacade {
    fun getForecast(startPoint: String, date: LocalDate): Forecast?
}
