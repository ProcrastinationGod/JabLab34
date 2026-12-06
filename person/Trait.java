package person;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public enum Trait {
    GREEDY(0.0),
    RISKY(0.15),
    CAUTIOUS(0.20), 
    ALCOHOLIC(-0.05),
    GENEROUS(0.0),
    HONEST(0.0),
    HUMANIST(0.0),
    SEAFAN(0.10); 

    private final double survivalSkill;
    private Trait oppositeTrait;

    static {
        setOpposites(GREEDY, GENEROUS);
        setOpposites(RISKY, CAUTIOUS);
    }

    private static void setOpposites(Trait first, Trait second) {
        first.oppositeTrait = second;
        second.oppositeTrait = first;
    }

    Trait(double survivalSkill) {
        this.survivalSkill = survivalSkill;
    }

    public double getSurvivalSkill() {
        return this.survivalSkill;
    }

    public static Set<Trait> randomSet() {
        Random rnd = new Random();
        return randomSet(1 + rnd.nextInt(3));
    }

    public static Set<Trait> randomSet(int amount) {
        Random rnd = new Random();
        Trait[] allTraits = values();
        if (amount < 1 || amount > allTraits.length) {
            throw new IllegalArgumentException(
                "Некорректное количество черт: " + amount + " (допустимо от 1 до " + allTraits.length + ")"
            );
        }

        List<Trait> pool = new ArrayList<>(List.of(allTraits));
        Collections.shuffle(pool, rnd);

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
