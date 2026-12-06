package CARS_HMS.classproject.infrastructure.services

import CARS_HMS.classproject.application.services.CancellationNotificationService
import CARS_HMS.classproject.application.services.RegistrationNotificationService
import CARS_HMS.classproject.application.services.PromotionNotificationService
import org.springframework.stereotype.Service
import org.slf4j.LoggerFactory

@Service
class HikeNotificationServiceImpl :
    CancellationNotificationService,
    RegistrationNotificationService,
    PromotionNotificationService {

    private val logger =
        LoggerFactory.getLogger(HikeNotificationServiceImpl::class.java)

    override fun notifyCancellation(
        hikerId: String,
        hikeId: String,
        reason: String
    ) {
        logger.info(
            "Hike {} cancelled for hiker {}",
            hikeId,
            hikerId
        )
    }

    override fun sendConfirmation(
        hikerId: String,
        hikeId: String
    ) {
        logger.info(
            "Registration confirmed for hiker {} on hike {}",
            hikerId,
            hikeId
        )
    }

    override fun sendWaitingListPosition(
        hikerId: String,
        hikeId: String,
        position: Int
    ) {
        logger.info(
            "Hiker {} waitlisted for hike {} at position {}",
            hikerId,
            hikeId,
            position
        )
    }

    override fun notifyPromotion(
        hikerId: String,
        hikeId: String
    ) {
        logger.info(
            "Hiker {} promoted from waiting list for hike {}",
            hikerId,
            hikeId
        )
    }
}