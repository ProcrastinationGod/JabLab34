package map.place;

import exception.InsufficientFundsException;
import person.Person;
import transport.Ship;

import java.util.HashSet;
import java.util.Set;

public class Port extends CityObject implements TransportHub<Ship> {
    private static final int MIN_SHIPS = 3;
    private static final long SHIP_HIRE_COST = 200;

    private final Set<Ship> shipsIn = new HashSet<>();

    public Port(String name, City city) {
        super(name, city);
    }

    public Set<Ship> getShips() {
        return Set.copyOf(this.shipsIn);
    }

    @Override
    public void parkTransport(Ship ship) {
        shipsIn.add(ship);
        ship.setLocation(this);
    }

    @Override
    public void removeTransport(Ship ship) {
        shipsIn.remove(ship);
    }

    // Нанять корабль в порту
    @Override
    public Ship hireTransport(Person client) throws InsufficientFundsException {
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

    // Пополняем порт кораблями, если их меньше минимума.
    private void ensureTransportAvailable() {
        while (shipsIn.size() < MIN_SHIPS) {
            Person captain = new Person(this);
            parkTransport(new Ship(this, captain));
        }
    }

    @Override
    public Class<Ship> getSupportedTransport() {
        return Ship.class;
    }
}
