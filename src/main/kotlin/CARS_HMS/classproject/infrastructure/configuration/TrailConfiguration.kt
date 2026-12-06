package CARS_HMS.classproject.infrastructure.configuration

import CARS_HMS.classproject.application.usecases.ListTrails
import CARS_HMS.classproject.application.usecases.implementation.ListTrailsImpl
import CARS_HMS.classproject.domain.trailmanagement.TrailRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class TrailConfiguration {

    @Bean
    fun listTrails(
        trailRepository: TrailRepository
    ): ListTrails {
        return ListTrailsImpl(trailRepository)
    }
}