package microarch.delivery.adapters.in.kafka;

import lombok.RequiredArgsConstructor;
import microarch.delivery.core.application.commands.CreateOrderCommand;
import microarch.delivery.core.application.commands.CreateOrderCommandHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import queues.basket.events.BasketEventsProto;

import java.util.UUID;

/**
 * Kafka-консьюмер событий из сервиса Basket.
 *
 * <p>
 * Слушает топик basket.events и при получении {@code BasketConfirmedIntegrationEvent} создаёт новый заказ на доставку.
 */
@Service
@RequiredArgsConstructor
public class BasketEventsConsumer {

    private final CreateOrderCommandHandler createOrderCommandHandler;

    @KafkaListener(topics = "${app.kafka.basket-events-topic}")
    public void listen(byte[] message) {
        try {
            var event = BasketEventsProto.BasketConfirmedIntegrationEvent.parseFrom(message);

            var commandResult = CreateOrderCommand.create(UUID.fromString(event.getBasketId()),
                    event.getVolume(),
                    event.getAddress().getStreet());
            if (commandResult.isFailure()) {
                throw new RuntimeException("Invalid command: " + commandResult.getError());
            }

            var handleResult = createOrderCommandHandler.handle(commandResult.getValue());
            if (handleResult.isFailure()) {
                throw new RuntimeException("Failed to handle command: " + handleResult.getError());
            }

        } catch (com.google.protobuf.InvalidProtocolBufferException ex) {
            throw new RuntimeException("Failed to parse protobuf message", ex);
        }
    }
}
