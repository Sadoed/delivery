package microarch.delivery.adapters.out.kafka;

import libs.ddd.DomainEvent;
import lombok.RequiredArgsConstructor;
import microarch.delivery.core.domain.model.order.events.OrderAssignedDomainEvent;
import microarch.delivery.core.domain.model.order.events.OrderCompletedDomainEvent;
import microarch.delivery.core.ports.DomainEventProducer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import queues.order.events.OrderEventsProto.OrderAssignedIntegrationEvent;
import queues.order.events.OrderEventsProto.OrderCompletedIntegrationEvent;

import java.util.concurrent.ExecutionException;

/**
 * Адаптер публикации доменных событий заказа в Kafka.
 *
 * <p>
 * Реализует порт {@link DomainEventProducer}. Конвертирует доменные события в Protobuf-формат и отправляет их в топик
 * order events синхронно.
 */
@Component
@RequiredArgsConstructor
public class KafkaDomainEventProducer implements DomainEventProducer {

    private final KafkaTemplate<String, byte[]> kafkaTemplate;

    @Value("${app.kafka.order-events-topic}")
    private String topic;

    /**
     * Публикует доменное событие в Kafka.
     *
     * @param event доменное событие для публикации; не должно быть {@code null}
     * @throws IllegalArgumentException если тип события не поддерживается
     * @throws RuntimeException         если отправка в Kafka прервана или завершилась ошибкой
     */
    @Override
    public void produce(DomainEvent event) {
        try {
            switch (event) {
                case OrderAssignedDomainEvent e -> {
                    var integrationEvent = OrderAssignedIntegrationEvent.newBuilder().setOrderId(e.getOrderId().toString())
                            .build();
                    kafkaTemplate.send(topic, e.getOrderId().toString(), integrationEvent.toByteArray()).get();
                }
                case OrderCompletedDomainEvent e -> {
                    var integrationEvent = OrderCompletedIntegrationEvent.newBuilder().setOrderId(e.getOrderId().toString())
                            .build();
                    kafkaTemplate.send(topic, e.getOrderId().toString(), integrationEvent.toByteArray()).get();
                }
                default -> throw new IllegalArgumentException("Unknown event type: " + event.getClass().getName());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Kafka publish interrupted", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Kafka publish failed", e);
        }
    }
}
