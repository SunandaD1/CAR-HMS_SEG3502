package CARS_HMS.classproject.infrastructure.configuration

import CARS_HMS.classproject.application.usecases.GetHikerProfile
import CARS_HMS.classproject.application.usecases.implementation.GetHikerProfileImpl
import CARS_HMS.classproject.domain.hikermanagement.HikerRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class HikerProfileConfiguration {

    @Bean
    fun getHikerProfile(
        hikerRepository: HikerRepository
    ): GetHikerProfile {
        return GetHikerProfileImpl(hikerRepository)
    }
}
