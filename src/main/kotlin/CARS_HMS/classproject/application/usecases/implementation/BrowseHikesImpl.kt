package CARS_HMS.classproject.application.usecases.implementation

import CARS_HMS.classproject.application.usecases.BrowseHikes
import CARS_HMS.classproject.application.dtos.queries.BrowseHikesRequest
import CARS_HMS.classproject.application.dtos.responses.HikeDto
import CARS_HMS.classproject.domain.hikemanagement.HikeRepository


class BrowseHikesImpl(
    private val repository: HikeRepository
) : BrowseHikes {

    override fun browseHikes(
        request: BrowseHikesRequest
    ): List<HikeDto> {
        TODO("CU01 not implemented yet")
    }
}
