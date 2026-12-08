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
        parkTransport(getSupportedTransport().cast(transport));
    }
}
