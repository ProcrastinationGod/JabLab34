package map.place;

import exception.InsufficientFundsException;
import person.Person;
import transport.Transport;

public interface TransportHub<T extends Transport> {
    Class<T> getSupportedTransport();
    T hireTransport(Person client) throws InsufficientFundsException;
    void parkTransport(T transport);
    void removeTransport(T transport);

    default void park(Transport transport) {
        // Попытка припарковать транспорт, если тип поддерживаемого транспорта не совпадает, то вылетает ошибка
        parkTransport(getSupportedTransport().cast(transport));
    }
}
