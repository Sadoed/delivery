package microarch.delivery.core.application.commands;

import libs.errs.Error;
import libs.errs.UnitResult;
import microarch.delivery.core.domain.model.kernel.Volume;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.ports.out.GeoClient;
import microarch.delivery.core.ports.out.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Обработчик команды создания заказа.
 *
 * <p>
 * Если заказ с таким идентификатором уже существует — возвращает успех без повторного создания (идемпотентность).
 * Местоположение доставки определяется через сервис Geo по улице из адреса заказа.
 */
@Service
public class CreateOrderCommandHandlerImpl implements CreateOrderCommandHandler {

    private final OrderRepository orderRepository;
    private final GeoClient geoClient;

    public CreateOrderCommandHandlerImpl(OrderRepository orderRepository, GeoClient geoClient) {
        this.orderRepository = orderRepository;
        this.geoClient = geoClient;
    }

    @Transactional
    @Override
    public UnitResult<Error> handle(CreateOrderCommand command) {
        if (orderRepository.findById(command.getOrderId()).isPresent())
            return UnitResult.success();

        var volumeResult = Volume.create(command.getVolume());
        if (volumeResult.isFailure())
            return UnitResult.failure(volumeResult.getError());

        var locationResult = geoClient.getLocation(command.getStreet());
        if (locationResult.isFailure())
            return UnitResult.failure(locationResult.getError());

        var orderResult = Order.create(command.getOrderId(), locationResult.getValue(), volumeResult.getValue());
        if (orderResult.isFailure())
            return UnitResult.failure(orderResult.getError());

        orderRepository.save(orderResult.getValue());
        return UnitResult.success();
    }
}
