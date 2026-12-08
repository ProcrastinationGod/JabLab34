package map;

import exception.EatenByWolvesException;
import exception.ShipCrashedException;
import exception.TravelDangerException;
import map.travel.Movable;

import java.util.Random;

public enum Terrain {
    CITY_ROAD(0.0) {
        @Override
        public void checkDanger(Link path, Movable mover) {
            // В городе безопасно
        }
    },
    ROAD(0.0) {
        @Override
        public void checkDanger(Link path, Movable mover) {
            // На обычной дороге безопасно
        }
    },
    OCEAN(0.03) {
        @Override
        public void checkDanger(Link path, Movable mover)
                throws ShipCrashedException {
            System.out.println("  [ОПАСНОСТЬ] На пути '" + path.name() + "' начался шторм!");

            double survivalChance = mover.getSurvivalSkill();

            if (RND.nextDouble() < survivalChance) {
                System.out.println("  [СПАСЕНИЕ] " + mover + " успешно пережил шторм (шанс выживания: "
                        + Math.round(survivalChance * 100) + "%)!");
            } else {
                throw new ShipCrashedException(path.name());
            }
        }
    },
    MOUNTAIN_ROAD(0.25) {
        @Override
        public void checkDanger(Link path, Movable mover)
                throws EatenByWolvesException {
            System.out.println("  [ОПАСНОСТЬ] На пути '" + path.name() + "' напала стая волков!");

            double survivalChance = Math.min(0.95, mover.getSurvivalSkill());

            if (RND.nextDouble() < survivalChance) {
                System.out.println("  [СПАСЕНИЕ] " + mover + " успешно отбился от стаи (шанс выживания: "
                        + Math.round(survivalChance * 100) + "%)!");
            } else {
                throw new EatenByWolvesException(path.name());
            }
        }
    };

    private static final Random RND = new Random();
    private final double baseDangerRate;

    Terrain(double baseDangerRate) {
        this.baseDangerRate = baseDangerRate;
    }

    public double getBaseDangerRate() {
        return baseDangerRate;
    }

    public abstract void checkDanger(Link path, Movable mover)
            throws TravelDangerException;
}
