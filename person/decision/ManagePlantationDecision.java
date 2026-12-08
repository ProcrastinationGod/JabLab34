package person.decision;

import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.TravelDangerException;

import map.place.Plantation;

import person.Trait;

import java.util.Objects;

public class ManagePlantationDecision extends Decision {
    private final Plantation plantation;

    public ManagePlantationDecision(Plantation plantation) {
        super("Разобраться с плантацией");
        this.plantation = Objects.requireNonNull(plantation, "Plantation не может быть null");
    }

    @Override
    protected void execute() throws NoRouteException, InsufficientFundsException, TravelDangerException {
        if (plantation == null) {
            System.out.println("  [РЕШЕНИЕ] У " + executer + " нет плантации!");
            return;
        }

        if (!executer.getLocation().equals(plantation)) {
            executer.moveTo(plantation);
        }

        // Считаем индекс гуманизма героя по его чертам
        int humanityScore = 0;
        if (executer.hasTrait(Trait.HUMANIST)) humanityScore += 3;
        if (executer.hasTrait(Trait.GENEROUS)) humanityScore += 1;
        if (executer.hasTrait(Trait.HONEST)) humanityScore += 1;
        if (executer.hasTrait(Trait.GREEDY)) humanityScore -= 2;

        if (humanityScore > 0) {
            System.out.println("Проявив гуманизм и щедрость, " + executer + " решил освободить рабов на плантации");
            plantation.freeSlaves();
        } else {
            System.out.println(executer + " решил оставить прежний порядок.");
        }
    }
}
