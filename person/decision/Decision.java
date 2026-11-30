package person.decision;

import exception.EatenByWolvesException;
import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.ShipCrashedException;
import person.Person;

public abstract class Decision {
    protected final Person hero;
    private final String title;

    public Decision(Person hero, String title) {
        this.hero = hero;
        this.title = title;
    }

    public final void run() throws NoRouteException, ShipCrashedException, InsufficientFundsException, EatenByWolvesException {
        System.out.println("\n>>> " + hero + " выполняет действие: " + title);
        execute();
        System.out.println("<<< Действие «" + title + "» закончилось.");
    }

    protected abstract void execute() throws NoRouteException, ShipCrashedException, InsufficientFundsException, EatenByWolvesException;
}
