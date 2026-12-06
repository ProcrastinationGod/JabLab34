package map.travel;

import exception.InsufficientFundsException;
import exception.TravelDangerException;
import map.Link;
import map.Terrain;
import map.place.TransportHub;
import person.Person;
import transport.Transport;

import java.util.List;
import java.util.Random;

public final class Journey {

    private static final Random RND = new Random();

    private Journey() { }

    public static void start(Movable mover, List<Link> route)
            throws TravelDangerException, InsufficientFundsException {
        for (Link path : route) {
            Terrain terrain = path.type();

            if (mover instanceof Person traveler && !mover.canTrasspass(terrain) && path.from() instanceof TransportHub<?> hub) {
                Transport transport = hub.hireTransport(traveler);

                if (transport.canTrasspass(terrain)) {
                    transport.board(traveler);
                    start(transport, List.of(path)); // Нужную часть проезжает транспорт
                    transport.disembark(traveler);

                    if (path.to() instanceof TransportHub<?> endHub
                            && endHub.getSupportedTransport().isInstance(transport)) {
                        parkSafely(endHub, transport);
                    }
                    continue; // Переходим к следующему отрезку маршрута
                } else {
                    parkSafely(hub, transport);
                }
            }

            // 2. Движение самого объекта (либо сам Transport, либо Person пешком)
            System.out.println("  [ПЕРЕМЕЩЕНИЕ] " + mover + " движется по маршруту '" + path.name() + "'");

            Person captain = (mover instanceof Transport t) ? t.getCaptain() : null;
            Person pedestrian = (mover instanceof Person p) ? p : null;

            try {
                for (int i = 0; i < path.ticks(); ++i) {
                    if (RND.nextDouble() < terrain.getBaseDangerRate()) {
                        terrain.checkDanger(path, pedestrian, captain, RND);
                    }
                }
            } catch (TravelDangerException e) {
                if (mover instanceof Transport t) {
                    t.destroy();
                } else if (pedestrian != null && pedestrian.isAlive()) {
                    pedestrian.die();
                }
                throw e;
            }

            mover.setLocation(path.to());
        }
    }

    private static <T extends Transport> void parkSafely(TransportHub<T> hub, Transport transport) {
        hub.parkTransport(hub.getSupportedTransport().cast(transport));
    }
}
