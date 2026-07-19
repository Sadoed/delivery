package microarch.delivery.adapters.in.http;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.GetOrdersApi;
import microarch.delivery.adapters.in.http.model.Order;
import microarch.delivery.core.application.queries.GetNotCompletedOrdersQueryHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * HTTP-адаптер для получения незавершённых заказов.
 */
@RestController
@RequiredArgsConstructor
public class GetOrdersController implements GetOrdersApi {

    private final GetNotCompletedOrdersQueryHandler getNotCompletedOrdersQueryHandler;

    @Override
    public ResponseEntity<List<Order>> getOrders() {
        var result = getNotCompletedOrdersQueryHandler.handle();
        if (result.isFailure())
            return ResponseEntity.internalServerError().build();

        var orders = result.getValue().stream()
                .map(dto -> {
                    var loc = new microarch.delivery.adapters.in.http.model.Location(dto.location().getX(),
                            dto.location().getY());
                    return new Order(dto.id(), loc);
                })
                .toList();
        return ResponseEntity.ok(orders);
    }
}
