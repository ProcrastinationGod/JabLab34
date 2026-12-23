package person.decision;

import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.TravelDangerException;

import person.Person;
import person.Trait;

import java.util.Set;
import java.util.Random;

public class EntrustMoneyDecision extends Decision {
    private final Set<Person> candidates;
    private final long amount;

    public EntrustMoneyDecision(Set<Person> candidates, long amount) {
        super("Доверить деньги на хранение");
        this.candidates = candidates;
        this.amount = amount;
    }

    @Override
    protected void execute() throws NoRouteException, InsufficientFundsException, TravelDangerException {
        // Выбираем наиболее надёжного человека из кандидатов
        Person bestTrustee = chooseTrustedPerson();
        if (bestTrustee == null) {
            System.out.println("  [РЕШЕНИЕ] " + executer.getName() + " не нашёл никого достойного доверия и оставил деньги при себе.");
            return;
        }

        System.out.println("  [РЕШЕНИЕ] " + "После оценки кандидатов выбран: " + bestTrustee.getName() + ".");

        // Отправляется прямо к доверенному лицу
        if (!executer.getLocation().equals(bestTrustee.getLocation())) {
            executer.moveTo(bestTrustee);
        }

        // Передает деньги
        executer.transferMoney(bestTrustee, amount);
    }

    private Person chooseTrustedPerson() {
        Person best = null;
        double bestScore = -10000;

        for (Person candidate : candidates) {
            if (candidate == null || !candidate.isAlive() || candidate.equals(executer)) {
                continue;
            }

            double score = 100.0;

            // Плюсует положительные черты
            if (candidate.hasTrait(Trait.HONEST)) score += 60;
            if (candidate.hasTrait(Trait.GENEROUS)) score += 30;
            if (candidate.hasTrait(Trait.CAUTIOUS)) score += 25;
            if (candidate.hasTrait(Trait.HUMANIST)) score += 20;

            // Минусуют отриц. черты
            if (candidate.hasTrait(Trait.GREEDY)) {
                score -= executer.hasTrait(Trait.CAUTIOUS) ? 90 : 60;
            }
            if (candidate.hasTrait(Trait.ALCOHOLIC)) {
                score -= 40;
            }
            if (candidate.hasTrait(Trait.RISKY)) {
                score -= executer.hasTrait(Trait.CAUTIOUS) ? 50 : 20;
            }

            // Рандом 
            Random rnd = new Random();
            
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
