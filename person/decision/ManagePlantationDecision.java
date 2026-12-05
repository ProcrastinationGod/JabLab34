package person.decision;

import exception.EatenByWolvesException;
import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.ShipCrashedException;
import finance.Ownable;
import map.place.Plantation;
import person.Trait;

public class ManagePlantationDecision extends Decision {

    public ManagePlantationDecision() {
        super("Разобраться с плантацией");
    }

    private Plantation findPlantation() {
        for (Ownable asset : executer.getAssets()) {
            if (asset instanceof Plantation) {
                return (Plantation) asset;
            }
        }
        return null;
    }

    @Override
    protected void execute() throws NoRouteException, ShipCrashedException, InsufficientFundsException, EatenByWolvesException {
        Plantation plantation = findPlantation();
        if (plantation == null) {
            System.out.println("У " + executer + " нет плантации!");
            return;
        }

        if (!executer.getLocation().equals(plantation)) {
            System.out.println(executer + " отправляется на плантацию '" + plantation + "'...");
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
