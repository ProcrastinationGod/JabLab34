package person.decision;

import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.TravelDangerException;
import person.Person;

public abstract class Decision {
    protected Person executer;
    private final String title;

    public Decision(String title) {
        this.title = title;
    }

    public final void run(Person executer) throws NoRouteException, InsufficientFundsException, TravelDangerException {
        this.executer = executer;
        System.out.println("  [РЕШЕНИЕ] " + executer.getName() + " выполняет действие: " + title);
        execute();
        System.out.println("  [РЕШЕНИЕ] " + "Действие '" + title + "' закончилось.");
    }

    protected abstract void execute() throws NoRouteException, InsufficientFundsException, TravelDangerException;
}
