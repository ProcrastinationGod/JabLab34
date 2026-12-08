package transport;
import map.Terrain;
import map.place.Port;
import person.Person;
import java.util.EnumSet;

public class Ship extends Transport {
    public Ship(Port location, Person owner) {
        super(location, owner, EnumSet.of(Terrain.OCEAN));
        this.name = "Корабль";
    }
}