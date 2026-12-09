package CARS_HMS.classproject.infrastructure.web

import CARS_HMS.classproject.application.dtos.responses.TrailDto
import CARS_HMS.classproject.application.usecases.ListTrails
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/admin/trails")
class AdminTrailController(
    private val listTrails: ListTrails
) {

    @GetMapping
    fun getTrails(): List<TrailDto> {
        return listTrails.listTrails()
    }
}
