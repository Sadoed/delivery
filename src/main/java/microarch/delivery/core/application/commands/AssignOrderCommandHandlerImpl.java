package microarch.delivery.core.application.commands;

import libs.ddd.DomainEventPublisher;
import libs.errs.Error;
import libs.errs.UnitResult;
import microarch.delivery.core.domain.services.DispatchOrderService;
import microarch.delivery.core.ports.CourierRepository;
import microarch.delivery.core.ports.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Обработчик команды назначения заказа.
 *
 * <p>
 * Берёт первый заказ в статусе {@code CREATED}, находит ближайшего доступного курьера через
 * {@link DispatchOrderService} и сохраняет изменения обоих агрегатов в одной транзакции. Если нет заказов или нет
 * доступных курьеров — возвращает успех без действий (идемпотентность).
 */
@Service
public class AssignOrderCommandHandlerImpl implements AssignOrderCommandHandler {

    private final OrderRepository orderRepository;
    private final CourierRepository courierRepository;
    private final DispatchOrderService dispatchOrderService;
    private final DomainEventPublisher domainEventPublisher;

    public AssignOrderCommandHandlerImpl(OrderRepository orderRepository, CourierRepository courierRepository,
                                         DispatchOrderService dispatchOrderService, DomainEventPublisher domainEventPublisher) {
        this.orderRepository = orderRepository;
        this.courierRepository = courierRepository;
        this.dispatchOrderService = dispatchOrderService;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Transactional
    @Override
    public UnitResult<Error> handle(AssignOrderCommand command) {
        var orderOpt = orderRepository.findFirstCreated();
        if (orderOpt.isEmpty())
            return UnitResult.success();

        var order = orderOpt.get();
        var couriers = courierRepository.findAll();

        var dispatchResult = dispatchOrderService.dispatch(order, couriers);
        if (dispatchResult.isFailure())
            return UnitResult.failure(dispatchResult.getError());

        var courier = dispatchResult.getValue();
        orderRepository.update(order);
        courierRepository.update(courier);
        domainEventPublisher.publish(List.of(order));
        return UnitResult.success();
    }
}
