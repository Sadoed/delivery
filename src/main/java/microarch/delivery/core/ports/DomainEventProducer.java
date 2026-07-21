package microarch.delivery.core.ports;

import libs.ddd.DomainEvent;

/**
 * Порт для публикации доменных событий во внешние системы.
 *
 * <p>
 * Скрывает инфраструктурные детали (Kafka, шина событий и т.д.) от прикладного уровня.
 */
public interface DomainEventProducer {

    /**
     * Публикует доменное событие.
     *
     * @param event событие для публикации; не должно быть {@code null}
     */
    void produce(DomainEvent event);
}
