package microarch.delivery.core.ports;

import libs.errs.Error;
import libs.errs.Result;
import microarch.delivery.core.domain.model.kernel.Location;

/**
 * Порт для получения геолокации по адресу.
 *
 * <p>
 * Обращается к внешнему сервису Geo для перевода адреса (улицы) в координаты на доске.
 */
public interface GeoClient {

    /**
     * Возвращает Location по названию улицы.
     *
     * @param street
     *            улица; обязательна
     *
     * @return {@code Result.success} с Location, либо {@code Result.failure} при ошибке
     */
    Result<Location, Error> getLocation(String street);
}
