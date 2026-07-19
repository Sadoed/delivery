package microarch.delivery.adapters.in.http;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.GetCouriersApi;
import microarch.delivery.adapters.in.http.model.Courier;
import microarch.delivery.core.application.queries.GetAllCouriersQueryHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * HTTP-адаптер для получения списка курьеров.
 */
@RestController
@RequiredArgsConstructor
public class GetCouriersController implements GetCouriersApi {

    private final GetAllCouriersQueryHandler getAllCouriersQueryHandler;

    @Override
    public ResponseEntity<List<Courier>> getCouriers() {
        var result = getAllCouriersQueryHandler.handle();
        if (result.isFailure())
            return ResponseEntity.internalServerError().build();

        var couriers = result.getValue().stream()
                .map(dto -> {
                    var loc = new microarch.delivery.adapters.in.http.model.Location(dto.location().getX(),
                            dto.location().getY());
                    return new Courier(dto.id(), dto.name(), loc);
                })
                .toList();
        return ResponseEntity.ok(couriers);
    }
}
