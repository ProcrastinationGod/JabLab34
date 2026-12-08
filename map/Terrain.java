package map;

import exception.EatenByWolvesException;
import exception.ShipCrashedException;
import exception.TravelDangerException;
import person.Person;

import java.util.Random;

public enum Terrain {
    CITY_ROAD(0.0) {
        @Override
        public void checkDanger(Link path, Person traveler, Person captain, Random rnd) {
            // В городе безопасно
        }
    },
    ROAD(0.0) {
        @Override
        public void checkDanger(Link path, Person traveler, Person captain, Random rnd) {
            // На обычной дороге безопасно
        }
    },
    OCEAN(0.03) {
        @Override
        public void checkDanger(Link path, Person traveler, Person captain, Random rnd)
                throws ShipCrashedException {
            System.out.println("  [ОПАСНОСТЬ] На пути '" + path.name() + "' начался шторм!");

            double survivalChance = (captain != null) ? captain.getSurvivalSkill() : 0.40;

            if (rnd.nextDouble() < survivalChance) {
                System.out.println("  [СПАСЕНИЕ] Корабль успешно пережил шторм (общий шанс выживания: "
                        + Math.round(survivalChance * 100) + "%)!");
            } else {
                throw new ShipCrashedException(path.name());
            }
        }
    },
    MOUNTAIN_ROAD(0.25) {
        @Override
        public void checkDanger(Link path, Person traveler, Person captain, Random rnd)
                throws EatenByWolvesException {
            System.out.println("  [ОПАСНОСТЬ] На пути '" + path.name() + "' напала стая волков!");

            double travelerSkill = (traveler != null) ? traveler.getSurvivalSkill() : 0.0;
            double captainSkill = (captain != null) ? captain.getSurvivalSkill() : 0.0;
            double survivalChance = Math.min(0.95, travelerSkill + captainSkill);

            if (rnd.nextDouble() < survivalChance) {
                System.out.println("  [СПАСЕНИЕ] Путники успешно отбились от стаи (общий шанс выживания: "
                        + Math.round(survivalChance * 100) + "%)!");
            } else {
                throw new EatenByWolvesException(path.name());
            }
        }
    };

    private final double baseDangerRate;

    Terrain(double baseDangerRate) {
        this.baseDangerRate = baseDangerRate;
    }

    public double getBaseDangerRate() {
        return baseDangerRate;
    }

    public abstract void checkDanger(Link path, Person traveler, Person captain, Random rnd)
            throws TravelDangerException;
}
