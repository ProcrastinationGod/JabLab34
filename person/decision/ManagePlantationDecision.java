package person.decision;

import exception.EatenByWolvesException;
import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.ShipCrashedException;
import map.place.Plantation;
import person.Person;
import person.Trait;

public class ManagePlantationDecision extends Decision {
    private final Plantation plantation;

    public ManagePlantationDecision(Person hero, Plantation plantation) {
        super(hero, "Разобраться с плантацией '" + plantation + "'");
        this.plantation = plantation;
    }

    @Override
    protected void execute() throws NoRouteException, ShipCrashedException, InsufficientFundsException, EatenByWolvesException {
        if (!hero.getLocation().equals(plantation)) {
            System.out.println(hero + " отправляется к плантации '" + plantation + "'...");
            hero.moveTo(plantation);
        }

        System.out.println(hero + " прибыл на место: " + plantation + " (работников на плантации: " + plantation.getWorkers().size() + ").");

        // Считаем «индекс гуманизма» героя по его чертам
        int humanityScore = 0;
        if (hero.hasTrait(Trait.HUMANIST)) humanityScore += 2;
        if (hero.hasTrait(Trait.GENEROUS)) humanityScore += 1;
        if (hero.hasTrait(Trait.HONEST)) humanityScore += 1;
        if (hero.hasTrait(Trait.GREEDY)) humanityScore -= 2;

        if (humanityScore > 0) {
            int freedCount = plantation.freeWorkers();
            System.out.println("Проявив гуманизм и щедрость, " + hero + " освободил людей: " + freedCount + " чел.!");
            System.out.println("Освобождённые работники: " + plantation.getWorkers());
        } else {
            System.out.println(hero + " решил оставить прежние порядки (освобождено: 0 чел.).");
        }
    }

}
