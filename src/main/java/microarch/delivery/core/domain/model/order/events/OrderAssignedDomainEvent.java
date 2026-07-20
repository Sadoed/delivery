package microarch.delivery.core.domain.model.order.events;

import libs.ddd.DomainEvent;
import lombok.Getter;
import microarch.delivery.core.domain.model.order.Order;

import java.util.UUID;

/**
 * Доменное событие: заказ назначен курьеру.
 *
 * <p>
 * Поднимается агрегатом {@link Order} при успешном переходе в статус {@code ASSIGNED}.
 */
@Getter
public final class OrderAssignedDomainEvent extends DomainEvent {

    private final UUID orderId;

    public OrderAssignedDomainEvent(Order order) {
        super();
        this.orderId = order.getId();
    }
}
