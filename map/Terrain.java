package map;

public enum Terrain {
    OCEAN(0.10),
    CITY_ROAD(0.0),
    ROAD(0.0),
    MOUNTAIN_ROAD(0.2);


    private final double baseDangerRate;

    Terrain(double baseDangerRate) {
        this.baseDangerRate = baseDangerRate;
    }

    public double getBaseDangerRate() {
        return baseDangerRate;
    }
}
