package map.travel;

import exception.EatenByWolvesException;
import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.ShipCrashedException;
import map.Terrain;
import map.place.Place;

public interface Movable {
    Place getLocation();
    void setLocation(Place location);
    boolean canTrasspass(Terrain terrain);

    void moveTo(Place destination) throws NoRouteException, ShipCrashedException, InsufficientFundsException, EatenByWolvesException;
}