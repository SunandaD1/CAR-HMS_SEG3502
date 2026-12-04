package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.CloseHike
import CARS_HMS.classproject.application.dtos.queries.CloseHikesRequest
import CARS_HMS.classproject.domain.hikemanagement.HikeRepository

class CloseHikeImpl(
    private val hikeRepository: HikeRepository
) : CloseHike {

    override fun closeExpiredRegistrations(
        request: CloseHikesRequest
    ): Int {
        TODO("CloseHike not implemented yet")
    }
}