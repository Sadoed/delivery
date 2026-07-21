package microarch.delivery.adapters.in.http;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.CreateOrderApi;
import microarch.delivery.adapters.in.http.model.CreateOrderResponse;
import microarch.delivery.adapters.in.http.model.NewOrder;
import microarch.delivery.core.application.commands.CreateOrderCommand;
import microarch.delivery.core.application.commands.CreateOrderCommandHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP-адаптер для создания заказа.
 */
@RestController
@RequiredArgsConstructor
public class CreateOrderController implements CreateOrderApi {

    private final CreateOrderCommandHandler createOrderCommandHandler;

    @Override
    public ResponseEntity<CreateOrderResponse> createOrder(NewOrder newOrder) {
        var commandResult = CreateOrderCommand.create(newOrder.getId(), newOrder.getVolume(),
                newOrder.getAddress().getStreet());
        if (commandResult.isFailure())
            return ResponseEntity.badRequest().build();

        var handleResult = createOrderCommandHandler.handle(commandResult.getValue());
        if (handleResult.isFailure())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();

        var response = new CreateOrderResponse();
        response.setOrderId(newOrder.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
