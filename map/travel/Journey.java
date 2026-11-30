package map.travel;

import exception.EatenByWolvesException;
import exception.InsufficientFundsException;
import exception.ShipCrashedException;
import map.Link;
import map.Terrain;
import map.place.City;
import map.place.Port;
import person.Condition;
import person.Person;
import person.Trait;
import transport.Cart;
import transport.Ship;
import transport.Transport;

import java.util.List;
import java.util.Random;
import java.util.Set;

public final class Journey {

    private Journey() { }

    // Для  человека
    public static void start(Person traveler, List<Link> route) throws ShipCrashedException, InsufficientFundsException, EatenByWolvesException {
        start(traveler, route, new Random());
    }

    public static void start(Person traveler, List<Link> route, Random rnd) throws ShipCrashedException, InsufficientFundsException, EatenByWolvesException {
        for (Link path : route) {
            if (path.type() == Terrain.OCEAN && path.from() instanceof Port port) {
                Ship ship = port.hireShip(traveler);
                traveler.setTransport(ship);

                  System.out.println("  [Путь] " + traveler + " плывёт на корабле по маршруту '" + path.name());

                start(ship, List.of(path), rnd);

                traveler.setTransport(null);
                traveler.setLocation(path.to());
                if (path.to() instanceof Port endPort) {
                    endPort.addShip(ship);
                }

            } else if ((path.type() == Terrain.ROAD || path.type() == Terrain.MOUNTAIN_ROAD) && path.from() instanceof City city) {
                Cart cart = city.hireCart(traveler);
                traveler.setTransport(cart);

                System.out.println("  [Путь] " + traveler + " едет на повозке по дороге '" + path.name());

                // Если в горах нападут волки считаем сумму навыков
                if (path.type() == Terrain.MOUNTAIN_ROAD) {
                    for (int i = 0; i < path.ticks(); ++i) {
                        checkMountainWolves(path, traveler, cart.getCaptain(), rnd);
                    }
                    cart.setLocation(path.to());
                } else {
                    start(cart, List.of(path), rnd);
                }

                traveler.setTransport(null);
                traveler.setLocation(path.to());
                if (path.to() instanceof City endCity) {
                    endCity.addCart(cart);
                }

            } else {
                System.out.println("  [Путь] " + traveler + " идёт пешком по маршруту '"+ path.name());
                if (path.type() == Terrain.MOUNTAIN_ROAD) {
                    for (int i = 0; i < path.ticks(); ++i) {
                        checkMountainWolves(path, traveler, null, rnd);
                    }
                }
                traveler.setLocation(path.to());
            }
        }
    }

    // Запуска для транспорта
    public static void start(Transport transport, List<Link> route)
            throws ShipCrashedException, EatenByWolvesException {
        start(transport, route, new Random());
    }

    public static void start(Transport transport, List<Link> route, Random rnd)
            throws ShipCrashedException, EatenByWolvesException {
        for (Link path : route) {
            for (int i = 0; i < path.ticks(); ++i) {
                checkDanger(path, transport, rnd);
            }
            transport.setLocation(path.to());
        }
    }

    // Проверка опасностей для транспорта
    private static void checkDanger(Link path, Transport transport, Random rnd)
            throws ShipCrashedException, EatenByWolvesException {
        Person captain = transport.getCaptain();

        switch (path.type()) {
            case CITY_ROAD:
            case ROAD:
                break;

            case OCEAN:
                double dangerRate = calculateShipDanger(transport);
                if (rnd.nextDouble() < dangerRate) {
                    throw new ShipCrashedException(path.name());
                }
                break;

            case MOUNTAIN_ROAD:
                checkMountainWolves(path, captain, null, rnd);
                break;

            default:
                break;
        }
    }

    // Проверка волков в горах
    private static void checkMountainWolves(Link path, Person traveler, Person coachman, Random rnd)
            throws EatenByWolvesException {
        if (rnd.nextDouble() < 0.15) { // 15% шанс встречи с волками за тик
            System.out.println("[ОПАСНОСТЬ] На пути '" + path.name() + "' напала стая волков!");

            // Суммируем рейтинг всех участников
            double teamSkill = calculatePersonSurvivalSkill(traveler) + calculatePersonSurvivalSkill(coachman);
            // Чем больше сумма навыков, тем выше шанс отбиться (от 10% до 95%)
            double survivalChance = Math.max(0.10, Math.min(0.95, teamSkill));

            if (rnd.nextDouble() < survivalChance) {
                System.out.println("[СПАСЕНИЕ] Путники успешно отбились от стаи (общий шанс выживания: "
                        + Math.round(survivalChance * 100) + "%)!");
            } else {
                throw new EatenByWolvesException(path.name());
            }
        }
    }

    // Вклад одного человека в выживание при встрече с волками
    private static double calculatePersonSurvivalSkill(Person person) {
        if (person == null) {
            return 0.0;
        }
        double skill = 0.40; // Базовый вклад одного человека

        if (person.hasTrait(Trait.RISKY)) skill += 0.20;
        if (person.hasTrait(Trait.CAUTIOUS)) skill += 0.15;
        if (person.hasTrait(Trait.SEAFAN)) skill += 0.05;
        if (person.getCondition() == Condition.DRUNK) skill -= 0.35;
        if (person.getCondition() == Condition.SLEEPY) skill -= 0.15;

        return skill;
    }

    // Проверка корабля и капитана в океане
    private static double calculateShipDanger(Transport transport) {
        Person captain = transport.getCaptain();
        if (captain == null) {
            return 0.05;
        }
        Set<Trait> captainTraits = captain.getTraits();
        Condition captainCondition = captain.getCondition();

        double overallDanger = (captainCondition != null) ? captainCondition.getTravelDanger() : 0.0;
        for (Trait trait : captainTraits) {
            overallDanger += trait.getTravelDanger();
        }
        
        return overallDanger;
    }
}
