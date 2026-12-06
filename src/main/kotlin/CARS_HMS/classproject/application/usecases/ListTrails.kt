package CARS_HMS.classproject.application.usecases

import CARS_HMS.classproject.application.dtos.responses.TrailDto

interface ListTrails {
    fun listTrails(): List<TrailDto>
}