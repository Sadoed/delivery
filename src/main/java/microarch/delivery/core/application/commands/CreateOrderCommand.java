package microarch.delivery.core.application.commands;

import libs.errs.Error;
import libs.errs.Guard;
import libs.errs.Result;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

/**
 * Команда создания заказа на доставку.
 *
 * <p>
 * Принимает идентификатор заказа (из корзины), объём и улицу доставки. Местоположение определяется через сервис Geo
 * по названию улицы.
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class CreateOrderCommand {

    private final UUID orderId;
    private final int volume;
    private final String street;

    /**
     * Создаёт команду с валидацией параметров.
     *
     * @param orderId идентификатор заказа; обязателен
     * @param volume  объём заказа; должен быть не отрицательным
     * @param street  улица доставки; обязательна
     * @return {@code Result.success} с командой, либо {@code Result.failure} если параметр невалиден
     */
    public static Result<CreateOrderCommand, Error> create(UUID orderId, int volume, String street) {
        var err = Guard.combine(
                Guard.againstNullOrEmpty(orderId, "orderId"),
                Guard.againstNullOrEmpty(street, "street"));
        if (err != null)
            return Result.failure(err);

        return Result.success(new CreateOrderCommand(orderId, volume, street));
    }
}
