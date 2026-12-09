package map.travel;

import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.TravelDangerException;
import map.Link;
import map.Terrain;
import map.place.Place;

public interface Movable {
    Place getLocation();
    void setLocation(Place location);
    boolean canTrasspass(Terrain terrain);
    double getTerrainMultiplier(Terrain terrain);
    void moveTo(Place destination) throws NoRouteException, TravelDangerException, InsufficientFundsException;
    void travelStep(Link path) throws TravelDangerException, InsufficientFundsException;
    void handleDisaster();
    double getSurvivalSkill();
}
