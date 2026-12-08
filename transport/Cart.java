package transport;

import map.Terrain;
import map.place.Place;
import person.Person;

import java.util.EnumSet;

public class Cart extends Transport {

    public Cart(Place location, Person owner) {
        super(location, owner, EnumSet.of(Terrain.ROAD, Terrain.CITY_ROAD, Terrain.MOUNTAIN_ROAD));
        this.name = "Повозка";
    }
}
