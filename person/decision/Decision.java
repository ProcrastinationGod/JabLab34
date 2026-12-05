package person.decision;

import exception.EatenByWolvesException;
import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.ShipCrashedException;
import person.Person;

public abstract class Decision {
    protected Person executer;
    private final String title;

    public Decision(String title) {
        this.title = title;
    }

    public final void run(Person executer) throws NoRouteException, ShipCrashedException, InsufficientFundsException, EatenByWolvesException {
        this.executer = executer;
        System.out.println("\n>>> " + executer + " выполняет действие: " + title);
        execute();
        System.out.println("<<< Действие '" + title + "' закончилось.");
    }

    protected abstract void execute() throws NoRouteException, ShipCrashedException, InsufficientFundsException, EatenByWolvesException;
}
