package seg3502.carhms.domain.weather.facade.implementation

import seg3502.carhms.application.services.WeatherService
import seg3502.carhms.domain.weather.entities.Forecast
import seg3502.carhms.domain.weather.facade.WeatherFacade
import java.time.LocalDate

class WeatherFacadeImpl(
    private val weatherService: WeatherService
) : WeatherFacade {
    override fun getForecast(startPoint: String, date: LocalDate): Forecast? =
        weatherService.getForecast(startPoint, date)
}
