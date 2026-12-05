package map.place;

import map.Terrain;

abstract class CityObject extends Place {
    protected City city;

    public CityObject(String name, City city) {
        super(name);
        this.city = city;
        this.connectTo(city, Terrain.CITY_ROAD, 0);
    }
    
    public City getCity() {
        return this.city;
    }
}
