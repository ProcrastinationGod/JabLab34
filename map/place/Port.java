package map.place;

import exception.InsufficientFundsException;
import map.Terrain;
import person.Person;
import transport.Ship;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Port extends CityObject implements TransportHub<Ship> {

    // 1. Поля и константы
    private static final int MIN_SHIPS = 3;
    private static final long SHIP_HIRE_COST = 200;

    private final Set<Ship> shipsIn = new HashSet<>();

    // 2. Конструктор
    public Port(String name, City city) {
        super(name, city);

        // Настраиваем разрешённые типы связей для порта (до соединения с городом!)
        supportedConnections.clear();
        supportedConnections.addAll(EnumSet.of(Terrain.CITY_ROAD, Terrain.OCEAN));

        city.connectTo(this, Terrain.CITY_ROAD, 1);
    }

    // 3. Геттеры
    public Set<Ship> getShips() {
        return Set.copyOf(this.shipsIn);
    }

    @Override
    public TransportHub<Ship> getTransportHub() {
        return this;
    }

    // 4. Реализация интерфейса TransportHub<Ship>
    @Override
    public Class<Ship> getSupportedTransport() {
        return Ship.class;
    }

    @Override
    public Ship hireTransport(Person client) throws InsufficientFundsException {
        Objects.requireNonNull(client, "Клиент не может быть null");
        ensureTransportAvailable();

        Ship chosenShip = shipsIn.iterator().next();
        Person owner = chosenShip.getOwner();

        if (owner != null && !owner.equals(client)) {
            client.transferMoney(owner, SHIP_HIRE_COST);
            System.out.println(client.getName() + " нанимает корабль у капитана " + owner.getName());
        }

        removeTransport(chosenShip);
        return chosenShip;
    }

    @Override
    public void parkTransport(Ship ship) {
        Objects.requireNonNull(ship, "Корабль не может быть null");
        shipsIn.add(ship);
        ship.setLocation(this);
    }

    @Override
    public void removeTransport(Ship ship) {
        shipsIn.remove(ship);
    }

    // 5. Приватные вспомогательные методы
    private void ensureTransportAvailable() {
        while (shipsIn.size() < MIN_SHIPS) {
            Person captain = new Person(this);
            parkTransport(new Ship(this, captain));
        }
    }
}