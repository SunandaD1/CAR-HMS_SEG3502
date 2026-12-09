package CARS_HMS.classproject.infrastructure.configuration

import CARS_HMS.classproject.application.usecases.GenerateTrailUsageReport
import CARS_HMS.classproject.application.usecases.implementation.GenerateTrailUsageReportImpl
import CARS_HMS.classproject.domain.hikemanagement.HikeRepository
import CARS_HMS.classproject.domain.registration.RegistrationRepository
import CARS_HMS.classproject.domain.trailmanagement.TrailRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class TrailReportConfiguration {

    @Bean
    fun generateTrailUsageReport(
        hikeRepository: HikeRepository,
        registrationRepository: RegistrationRepository,
        trailRepository: TrailRepository
    ): GenerateTrailUsageReport {

        return GenerateTrailUsageReportImpl(
            hikeRepository,
            registrationRepository,
            trailRepository
        )
    }
}
