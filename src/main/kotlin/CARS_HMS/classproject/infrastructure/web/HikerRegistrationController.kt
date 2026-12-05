package CARS_HMS.classproject.infrastructure.web

import CARS_HMS.classproject.application.dtos.queries.RegisterHikerRequest
import CARS_HMS.classproject.application.dtos.responses.HikerDto
import CARS_HMS.classproject.application.usecases.RegisterHiker
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/hikers")
class HikerRegistrationController(
    private val registerHiker: RegisterHiker
) {

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(
        @RequestBody request: RegisterHikerRequest
    ): HikerDto {
        return registerHiker.registerHiker(request)
    }
}
