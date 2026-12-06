package exception;

public class ShipCrashedException extends TravelDangerException {
    public ShipCrashedException(String routeName) {
        super("Корабль разбился во время шторма на маршруте '" + routeName + "'");
    }
}
