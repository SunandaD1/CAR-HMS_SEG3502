package CARS_HMS.classproject.application.services

import CARS_HMS.classproject.domain.trailmanagement.Trail

interface TrailDataService {

    fun findTrail(trailId: String): Trail?
}