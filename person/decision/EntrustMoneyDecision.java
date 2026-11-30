package person.decision;

import exception.EatenByWolvesException;
import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.ShipCrashedException;
import person.Condition;
import person.Person;
import person.Trait;

import java.util.Collection;
import java.util.Random;

public class EntrustMoneyDecision extends Decision {
    private static final Random rnd = new Random();
    private final Collection<Person> candidates;
    private final long amount;

    public EntrustMoneyDecision(Person hero, Collection<Person> candidates, long amount) {
        super(hero, "Доверить деньги на хранение");
        this.candidates = candidates;
        this.amount = amount;
    }

    @Override
    protected void execute() throws NoRouteException, ShipCrashedException, InsufficientFundsException, EatenByWolvesException {
        // Выбираем наиболее надёжного человека из кандидатов
        Person bestTrustee = chooseBestTrustee();
        if (bestTrustee == null) {
            System.out.println(hero + " не нашёл никого достойного доверия и оставил деньги при себе.");
            return;
        }

        System.out.println("После оценки кандидатов выбран: " + bestTrustee + " (находится в: " + bestTrustee.getLocation() + ").");

        // Отправляемся прямо к доверенному лицу
        if (!hero.getLocation().equals(bestTrustee.getLocation())) {
            System.out.println(hero + " отправляется к " + bestTrustee + "...");
            hero.moveTo(bestTrustee);
        }

        // Передает деньги
        hero.transferMoney(bestTrustee, amount);
        System.out.println(hero + " прибыл в " + hero.getLocation() + " и передал " + amount + " монет. Остаток у героя: " + hero.getBalance());
    }

    private Person chooseBestTrustee() {
        Person best = null;
        double bestScore = -10000;

        for (Person candidate : candidates) {
            if (candidate == null || !candidate.isAlive() || candidate.equals(hero)) {
                continue;
            }

            double score = 100.0;

            // Влияние текущего состояния
            if (candidate.getCondition() == Condition.DRUNK) {
                score -= hero.hasTrait(Trait.CAUTIOUS) ? 120 : 80;
            } else if (candidate.getCondition() == Condition.SLEEPY) {
                score -= 20;
            }

            // Плюсует положительные черты
            if (candidate.hasTrait(Trait.HONEST)) score += 60;
            if (candidate.hasTrait(Trait.GENEROUS)) score += 30;
            if (candidate.hasTrait(Trait.CAUTIOUS)) score += 25;
            if (candidate.hasTrait(Trait.HUMANIST)) score += 20;

            // Минусуют отриц. черты
            if (candidate.hasTrait(Trait.GREEDY)) {
                score -= hero.hasTrait(Trait.CAUTIOUS) ? 90 : 60;
            }
            if (candidate.hasTrait(Trait.ALCOHOLIC)) {
                score -= 40;
            }
            if (candidate.hasTrait(Trait.RISKY)) {
                score -= hero.hasTrait(Trait.CAUTIOUS) ? 50 : 20;
            }

            // Рандом 
            double randomFactor = (rnd.nextDouble() * 30.0) - 15.0;
            score += randomFactor;

            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }
}
