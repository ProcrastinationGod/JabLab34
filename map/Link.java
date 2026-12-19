package map;

import map.place.Place;

// Ребра, соединяющие граф 
public record Link(Place from, Place to, int ticks, Terrain type, String name) {
}
    