package CARS_HMS.classproject.infrastructure.web

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(IllegalArgumentException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleInvalidRequest(
        exception: IllegalArgumentException
    ): Map<String, String> {
        return mapOf(
            "error" to "Invalid request"
        )
    }
}
