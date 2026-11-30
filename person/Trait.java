package person;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

public enum Trait {
    GREEDY(0.0),
    RISKY(0.01),
    CAUTIOUS(-0.02),
    ALCOHOLIC(0.01),
    GENEROUS(0.0),
    HONEST(0.0),
    HUMANIST(0.0),
    SEAFAN(0.0);
    
    private static final Random RND = new Random();
    private final double travelDanger;

    Trait(double travelDanger) {
        this.travelDanger = travelDanger;
    }

    public double getTravelDanger() {
        return this.travelDanger;
    }

    // Генерация набора черт
    public static Set<Trait> randomSet() {
        Trait[] allTraits = values();
        Set<Trait> result = EnumSet.noneOf(Trait.class);
        if (allTraits.length == 0) {
            return result;
        }
        int count = 1 + RND.nextInt(Math.min(3, allTraits.length));
        while (result.size() < count) {
            result.add(allTraits[RND.nextInt(allTraits.length)]);
        }
        return result;
    }
}