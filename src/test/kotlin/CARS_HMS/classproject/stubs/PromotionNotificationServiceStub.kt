package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.application.services.PromotionNotificationService

class PromotionNotificationServiceStub :
    PromotionNotificationService {

    val notifiedHikers = mutableListOf<String>()

    override fun notifyPromotion(
        hikerId: String,
        hikeId: String
    ) {
        notifiedHikers.add(hikerId)
    }
}