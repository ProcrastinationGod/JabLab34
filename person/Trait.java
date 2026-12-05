package person;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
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
    private Trait oppositeTrait;

    static {
        setOpposites(GREEDY, GENEROUS);
        setOpposites(RISKY, CAUTIOUS);
    }

    private static void setOpposites(Trait first, Trait second) {
        first.oppositeTrait = second;
        second.oppositeTrait = first;
    }

    Trait(double travelDanger) {
        this.travelDanger = travelDanger;
    }

    public double getTravelDanger() {
        return this.travelDanger;
    }

    public static Set<Trait> randomSet() {
        return randomSet(1 + RND.nextInt(3));
    }

    public static Set<Trait> randomSet(int amount) {
        Trait[] allTraits = values();
        if (amount < 1 || amount > allTraits.length) {
            throw new IllegalArgumentException(
                "Некорректное количество черт: " + amount + " (допустимо от 1 до " + allTraits.length + ")"
            );
        }

        List<Trait> pool = new ArrayList<>(List.of(allTraits));
        Collections.shuffle(pool, RND);

        Set<Trait> result = EnumSet.noneOf(Trait.class);
        for (Trait candidate : pool) {
            if (result.size() == amount) {
                break;
            }
            if (candidate.oppositeTrait == null || !result.contains(candidate.oppositeTrait)) {
                result.add(candidate);
            }
        }
        return result;
    }
}
