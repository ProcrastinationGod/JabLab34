package map.place;

import exception.InsufficientFundsException;
import person.Person;
import transport.Ship;

import java.util.HashSet;
import java.util.Set;

public class Port extends CityObject {
    private static final int MIN_SHIPS = 3;
    private static final long SHIP_HIRE_COST = 200;

    private final Set<Ship> shipsIn = new HashSet<>();

    public Port(String name, City city) {
        super(name, city);
    }

    public Set<Ship> getShips() {
        return Set.copyOf(this.shipsIn);
    }

    public void addShip(Ship ship) {
        shipsIn.add(ship);
        ship.setLocation(this);
    }

    public void removeShip(Ship ship) {
        shipsIn.remove(ship);
    }

    // Пополняем порт кораблями, если их меньше 3
    private void ensureShipsAvailable() {
        while (shipsIn.size() < MIN_SHIPS) {
            Person captain = new Person(this);
            addShip(new Ship(this, captain));
        }
    }

    // Нанять корабль в порту
    public Ship hireShip(Person client) throws InsufficientFundsException {
        ensureShipsAvailable();

        Ship chosenShip = shipsIn.iterator().next();

        Person owner = chosenShip.getOwner();
        if (owner != null && !owner.equals(client)) {
            client.transferMoney(owner, SHIP_HIRE_COST);
        }

        removeShip(chosenShip);
        return chosenShip;
    }
}
