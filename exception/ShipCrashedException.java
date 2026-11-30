package exception;

public class ShipCrashedException extends Exception {
    private final String region;

    public ShipCrashedException(String region) {
        super();
        this.region = region;
    }

    public String getRegion() {
        return region;
    }

    @Override
    public String getMessage() {
        return "Корабль разбился на маршруте «" + region + "»";
    }
}