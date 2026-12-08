package map.travel;

import exception.InsufficientFundsException;
import exception.TravelDangerException;
import map.Link;

import java.util.List;
import java.util.Objects;
import java.util.Random;

public final class Journey {

    private Journey() { }

    public static void start(Movable mover, List<Link> route)
            throws TravelDangerException, InsufficientFundsException {
        Objects.requireNonNull(mover, "Movable не может быть null");
        Objects.requireNonNull(route, "Route не может быть null");

        for (Link path : route) {
            mover.travelStep(path);
        }
    }

    public static void runTicks(Movable mover, Link path) throws TravelDangerException {
        try {
            Random rnd = new Random();
            for (int i = 0; i < path.ticks(); ++i) {
                if (rnd.nextDouble() < path.type().getBaseDangerRate()) {
                    path.type().checkDanger(path, mover);
                }
            }
        } catch (TravelDangerException e) {
            mover.handleDisaster();
            throw e;
        }
    }

}
