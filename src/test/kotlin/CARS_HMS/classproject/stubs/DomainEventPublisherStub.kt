package CARS_HMS.classproject.stubs

import CARS_HMS.classproject.application.services.DomainEventPublisher

class DomainEventPublisherStub : DomainEventPublisher {

    val events = mutableListOf<Any>()

    override fun publish(event: Any) {
        events.add(event)
    }

    fun clear() {
        events.clear()
    }
}