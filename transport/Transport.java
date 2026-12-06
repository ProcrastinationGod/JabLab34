package transport;

import finance.Ownable;
import map.Link;
import map.Terrain;
import map.place.Place;
import map.travel.Journey;
import map.travel.Movable;
import map.travel.PathFinder;
import person.Person;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.HashSet;

import exception.TravelDangerException;
import exception.InsufficientFundsException;
import exception.NoRouteException;

public abstract class Transport implements Ownable, Movable {
    private static int nextId = 1;

    private final int id;
    private Person owner;
    private Person driver;
    private Place location;
    private final EnumSet<Terrain> supportedTerrain;
    private final Set<Person> passengers = new HashSet<>();
    private boolean destroyed = false;

    public Transport(Place location, Person owner, EnumSet<Terrain> supportedTerrain) {
        this.id = nextId++;
        this.location = location;
        this.owner = owner;
        this.driver = owner; // По умолчанию владелец сам управляет транспортом
        this.supportedTerrain = supportedTerrain;
    }

    public void board(Person person) {
        Objects.requireNonNull(person, "Person не может быть null");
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
        
        owner.removeAsset(this);

        driver.setTransport(null);
        if (driver.isAlive()) {
            driver.die();
        }

        for (Person passenger : passengers) {
            passenger.setTransport(null);
            if (passenger.isAlive()) {
                passenger.die();   
            }
        }

        passengers.clear();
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
        this.driver.setLocation(location);
        for (Person passenger : passengers) {
            passenger.setLocation(location);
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
        return this.supportedTerrain;
    }

    @Override
    public boolean canTrasspass(Terrain terrain) {
        return supportedTerrain.contains(terrain);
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

    @Override
    public void moveTo(Place destination) throws NoRouteException, TravelDangerException, InsufficientFundsException {
        Objects.requireNonNull("Place не может быть null");
        List<Link> route = PathFinder.findPath(this.location, destination, this);
        Journey.start(this, route);
    }

    @Override
    public String toString() {
        return "Корабль";
    }
}
