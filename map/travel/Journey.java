package map.travel;

import exception.InsufficientFundsException;
import exception.TravelDangerException;
import map.Link;
import map.Terrain;
import map.place.TransportHub;
import person.Person;
import transport.Transport;

import java.util.List;
import java.util.Objects;
import java.util.Random;

public final class Journey {

    private static final Random RND = new Random();

    private Journey() { }

    // 1. Start для человека (Person)
    public static void start(Person traveler, List<Link> route)
            throws TravelDangerException, InsufficientFundsException {
        Objects.requireNonNull(traveler, "Person traveler не может быть null");
        Objects.requireNonNull(route, "List<Link> route не может быть null");
        
        for (Link path : route) {
            Terrain terrain = path.type();
            TransportHub<?> startHub = path.from().getTransportHub();

            if (!traveler.canTrasspass(terrain) && startHub != null) {
                Transport transport = startHub.hireTransport(traveler);
                transport.board(traveler);

                start(transport, List.of(path));

                transport.disembark(traveler);
                TransportHub<?> endHub = path.to().getTransportHub();
                if (endHub != null && endHub.getSupportedTransport().isInstance(transport)) {
                    parkSafely(endHub, transport);
                }
                continue;
            }

            // Пеший проход отрезка
            System.out.println("  [ПЕРЕМЕЩЕНИЕ] " + traveler + " идёт пешком по маршруту '" + path.name() + "'");
            try {
                for (int i = 0; i < path.ticks(); ++i) {
                    if (RND.nextDouble() < terrain.getBaseDangerRate()) {
                        terrain.checkDanger(path, traveler, null, RND);
                    }
                }
            } catch (TravelDangerException e) {
                if (traveler.isAlive()) {
                    traveler.die();
                }
                throw e;
            }
            traveler.setLocation(path.to());
        }
    }

    // 2. Start для транспорта (Transport)
    public static void start(Transport transport, List<Link> route)
            throws TravelDangerException {
        Objects.requireNonNull(transport, "Transport не может быть null");
        Objects.requireNonNull(route, "List<link> route не может быть null");

        for (Link path : route) {
            Terrain terrain = path.type();
            System.out.println("  [ПЕРЕМЕЩЕНИЕ] " + transport + " движется по маршруту '" + path.name() + "'");

            try {
                for (int i = 0; i < path.ticks(); ++i) {
                    if (RND.nextDouble() < terrain.getBaseDangerRate()) {
                        terrain.checkDanger(path, null, transport.getCaptain(), RND);
                    }
                }
            } catch (TravelDangerException e) {
                transport.destroy();
                throw e;
            }
            transport.setLocation(path.to());
        }
    }

    private static <T extends Transport> void parkSafely(TransportHub<T> hub, Transport transport) {
        hub.parkTransport(hub.getSupportedTransport().cast(transport));
    }
}
