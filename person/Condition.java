package person;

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
}
