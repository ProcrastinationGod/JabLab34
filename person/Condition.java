package person;

import java.util.Set;
import java.util.Random;

public enum Condition {
    NORMAL(0.0),
    DRUNK(0.06),
    SLEEPY(0.04);

    private final double travelDanger;

    Condition(double travelDanger) {
        this.travelDanger = travelDanger;
    }

    public double getTravelDanger() {
        return this.travelDanger;
    }
    
    public static Condition generateRandomCondition(Set<Trait> traits) {
        Random RND = new Random();

        if (traits.contains(Trait.ALCOHOLIC) && RND.nextDouble() < 0.8) {
            return Condition.DRUNK;
        }
        Condition[] conditions = Condition.values();
        return conditions[RND.nextInt(conditions.length)];
    }
}
