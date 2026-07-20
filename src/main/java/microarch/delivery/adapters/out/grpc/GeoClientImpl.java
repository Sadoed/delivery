package microarch.delivery.adapters.out.grpc;

import clients.geo.GeoGrpc;
import clients.geo.GeoProto;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PreDestroy;
import libs.errs.Error;
import libs.errs.Result;
import microarch.delivery.ApplicationProperties;
import microarch.delivery.core.domain.model.kernel.Location;
import microarch.delivery.core.ports.out.GeoClient;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * gRPC-адаптер для взаимодействия с сервисом Geo.
 *
 * <p>
 * Переводит название улицы в координаты на доске, обращаясь к Geo Service по gRPC.
 */
@Service
public class GeoClientImpl implements GeoClient {

    private final ManagedChannel channel;
    private final GeoGrpc.GeoBlockingStub stub;

    public GeoClientImpl(ApplicationProperties properties) {
        this.channel = ManagedChannelBuilder
                .forAddress(properties.getGrpc().getGeoService().getHost(),
                        properties.getGrpc().getGeoService().getPort())
                .usePlaintext()
                .build();
        this.stub = GeoGrpc.newBlockingStub(channel);
    }

    @PreDestroy
    public void shutdown() {
        if (!channel.isShutdown()) {
            channel.shutdown();
        }
    }

    @Override
    public Result<Location, Error> getLocation(String street) {
        Objects.requireNonNull(street, "street must not be null");

        var request = GeoProto.GetGeolocationRequest.newBuilder()
                .setStreet(street)
                .build();

        var response = stub.getGeolocation(request);

        return Location.create(response.getLocation().getX(), response.getLocation().getY());
    }
}
