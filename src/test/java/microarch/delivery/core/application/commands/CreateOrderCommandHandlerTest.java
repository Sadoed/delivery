package microarch.delivery.core.application.commands;

import libs.errs.Result;
import microarch.delivery.core.domain.model.kernel.Location;
import microarch.delivery.core.domain.model.kernel.Volume;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.ports.out.GeoClient;
import microarch.delivery.core.ports.out.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateOrderCommandHandlerTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private GeoClient geoClient;

    @InjectMocks
    private CreateOrderCommandHandlerImpl handler;

    @Test
    void handle_withValidCommand_savesOrderAndReturnsSuccess() {
        var location = Location.create(5, 5).getValueOrThrow();
        var command = CreateOrderCommand.create(UUID.randomUUID(), 5, "Ленина").getValueOrThrow();
        when(orderRepository.findById(command.getOrderId())).thenReturn(Optional.empty());
        when(geoClient.getLocation(command.getStreet())).thenReturn(Result.success(location));

        var result = handler.handle(command);

        assertThat(result.isSuccess()).isTrue();
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void handle_whenOrderAlreadyExists_doesNotSaveAndReturnsSuccess() {
        var orderId = UUID.randomUUID();
        var command = CreateOrderCommand.create(orderId, 5, "Ленина").getValueOrThrow();
        var existingOrder = Order
                .create(orderId, Location.create(1, 1).getValueOrThrow(), Volume.create(5).getValueOrThrow())
                .getValueOrThrow();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(existingOrder));

        var result = handler.handle(command);

        assertThat(result.isSuccess()).isTrue();
        verify(orderRepository, never()).save(any());
    }

    @Test
    void create_withNullOrderId_returnsFailure() {
        var result = CreateOrderCommand.create(null, 5, "Ленина");

        assertThat(result.isFailure()).isTrue();
    }
}
