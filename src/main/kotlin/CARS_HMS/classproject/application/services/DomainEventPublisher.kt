package CARS_HMS.classproject.application.services

interface DomainEventPublisher {

    fun publish(event: Any)
}