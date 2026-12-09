package map.place;

import map.Terrain;

import java.util.Objects;

abstract class CityObject extends Place {
    protected City city;

    public CityObject(String name, City city) {
        super(name);
        this.city = Objects.requireNonNull(city, "City не может быть null");
        this.connectTo(city, Terrain.CITY_ROAD, 0);
    }
    
    public City getCity() {
        return this.city;
    }
}
