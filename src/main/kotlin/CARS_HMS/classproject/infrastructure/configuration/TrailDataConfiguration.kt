package CARS_HMS.classproject.infrastructure.configuration

import CARS_HMS.classproject.infrastructure.persistence.entities.TrailEntity
import CARS_HMS.classproject.infrastructure.persistence.repositories.JpaTrailRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.io.ClassPathResource

@Configuration
class TrailDataConfiguration {

    @Bean
    fun initializeTrailData(
        repository: JpaTrailRepository
    ): CommandLineRunner {

        return CommandLineRunner {

            ClassPathResource("ncc-trails.csv")
                .inputStream
                .bufferedReader()
                .useLines { lines ->

                    lines.drop(1)
                        .filter { it.isNotBlank() }
                        .forEach { line ->

                            val values = line.split(",")

                            require(values.size == 7) {
                                "Invalid trail data: $line"
                            }

                            val trail = TrailEntity(
                                trailId = values[0].trim(),
                                name = values[1].trim(),
                                startingPoint = values[2].trim(),
                                difficulty = values[3].trim(),
                                hikingAllowed = values[4]
                                    .trim()
                                    .toBooleanStrict(),
                                openingDate = values[5].trim(),
                                closingDate = values[6].trim()
                            )

                            repository.save(trail)
                        }
                }
        }
    }
}