package person;

import java.util.Set;
import java.util.Random;

public enum Condition {
    NORMAL(0.0),
    DRUNK(-0.2),
    SLEEPY(-0.1);

    private final double survivalSkill;

    Condition(double survivalSkill) {
        this.survivalSkill = survivalSkill;
    }

    public double getSurvivalSkill() {
        return this.survivalSkill;
    }
    
    public static Condition generateRandomCondition(Set<Trait> traits) {
        Random rnd = new Random();

        if (traits.contains(Trait.ALCOHOLIC) && rnd.nextDouble() < 0.8) {
            return Condition.DRUNK;
        }
        Condition[] conditions = Condition.values();
        return conditions[rnd.nextInt(conditions.length)];
    }
}
