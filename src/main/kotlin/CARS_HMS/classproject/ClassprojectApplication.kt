package CARS_HMS.classproject

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class ClassprojectApplication

fun main(args: Array<String>) {
    runApplication<ClassprojectApplication>(*args)
}