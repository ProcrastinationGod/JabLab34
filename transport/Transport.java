package transport;

import exception.NoRouteException;
import exception.TravelDangerException;
import finance.Ownable;
import map.Link;
import map.Terrain;
import map.place.Place;
import map.travel.Journey;
import map.travel.Movable;
import map.travel.PathFinder;
import person.Person;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class Transport implements Ownable, Movable {

    // 1. Поля
    private static int nextId = 1;

    private final int id;
    private Person owner;
    private Person driver;
    private Place location;
    private final EnumSet<Terrain> supportedTerrain;
    private final Set<Person> passengers = new HashSet<>();
    private boolean destroyed = false;

    // 2. Конструктор
    public Transport(Place location, Person owner, EnumSet<Terrain> supportedTerrain) {
        this.id = nextId++;
        this.location = Objects.requireNonNull(location, "Локация не может быть null");
        this.owner = owner;
        this.driver = owner; // По умолчанию владелец сам управляет транспортом
        this.supportedTerrain = Objects.requireNonNull(supportedTerrain, "Список местностей не может быть null");
    }

    // 3. Управление пассажирами и жизненным циклом
    public void board(Person person) {
        Objects.requireNonNull(person, "Person не может быть null");
        if (destroyed) {
            throw new IllegalStateException("Нельзя сесть на разрушенный транспорт");
        }
        passengers.add(person);
        person.setTransport(this);
    }

    public void disembark(Person person) {
        Objects.requireNonNull(person, "Person не может быть null");
        passengers.remove(person);
        person.setTransport(null);
    }

    public void destroy() {
        if (destroyed) {
            return;
        }
        this.destroyed = true;

        if (owner != null) {
            owner.removeAsset(this);
        }

        if (driver != null) {
            driver.setTransport(null);
            if (driver.isAlive()) {
                driver.die();
            }
        }

        for (Person passenger : passengers) {
            passenger.setTransport(null);
            if (passenger.isAlive()) {
                passenger.die();
            }
        }

        passengers.clear();
    }

    // 4. Геттеры и сеттеры
    public int getId() {
        return id;
    }

    public void setDriver(Person driver) {
        this.driver = driver;
    }

    public Person getCaptain() {
        return this.driver;
    }

    @Override
    public void setLocation(Place location) {
        this.location = location;
        if (this.driver != null && this.driver.isAlive()) {
            this.driver.setLocation(location);
        }
        for (Person passenger : passengers) {
            if (passenger.isAlive()) {
                passenger.setLocation(location);
            }
        }
    }

    @Override
    public Place getLocation() {
        return this.location;
    }

    @Override
    public Person getOwner() {
        return this.owner;
    }

    public void setOwner(Person owner) {
        this.owner = owner;
    }

    public EnumSet<Terrain> getSupportedTerrain() {
        return EnumSet.copyOf(this.supportedTerrain);
    }

    // 5. Реализация интерфейса Movable
    @Override
    public boolean canTrasspass(Terrain terrain) {
        return supportedTerrain.contains(terrain);
    }

    @Override
    public final double getTerrainMultiplier(Terrain terrain) {
        return 1.0;
    }

    @Override
    public void moveTo(Place destination) throws NoRouteException, TravelDangerException {
        Objects.requireNonNull(destination, "Place не может быть null");
        if (destroyed) {
            throw new IllegalStateException("Разрушенный транспорт не может перемещаться");
        }
        List<Link> route = PathFinder.findPath(this.location, destination, this);
        Journey.start(this, route);
    }

    // 6. Методы Object
    @Override
    public String toString() {
        return getClass().getSimpleName() + " #" + id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transport transport = (Transport) o;
        return id == transport.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}