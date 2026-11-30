import exception.EatenByWolvesException;
import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.ShipCrashedException;
import map.Terrain;
import map.place.City;
import map.place.House;
import map.place.Plantation;
import map.place.Port;
import person.Condition;
import person.LifeStatus;
import person.Person;
import person.Trait;
import person.decision.Decision;
import person.decision.EntrustMoneyDecision;
import person.decision.ManagePlantationDecision;

import java.util.EnumSet;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // СОЗДАНИЕ КАРТЫ МИРА

        // Португалия
        City lisbon = new City("Лиссабон");
        Port lisbonPort = new Port("Порт Лиссабона", lisbon);

        // Испания (Мадрид и город у подножия Пиренеев — Памплона)
        City madrid = new City("Мадрид");
        City pamplona = new City("Памплона");

        // Франция (город у гор — Тулуза и портовый город Кале)
        City toulouse = new City("Тулуза");
        City calais = new City("Кале");
        Port calaisPort = new Port("Порт Кале", calais);

        // Англия
        City london = new City("Лондон");
        Port londonPort = new Port("Порт Лондона", london);

        // Бразилия
        City saoPaulo = new City("Сан-Паулу");
        Port saoPauloPort = new Port("Порт Сан-Паулу", saoPaulo);

        // Сухопутный путь через Испанию, Пиренеи и Францию:
        lisbon.connectTo(madrid, Terrain.ROAD, 6, "Дорога Лиссабон — Мадрид");
        madrid.connectTo(pamplona, Terrain.ROAD, 4, "Дорога Мадрид — Памплона");
        pamplona.connectTo(toulouse, Terrain.MOUNTAIN_ROAD, 6, "Перевал через Пиренеи");
        toulouse.connectTo(calais, Terrain.ROAD, 8, "Дорога Тулуза — Кале");

        // Морские пути (через порты):
        calaisPort.connectTo(londonPort, Terrain.OCEAN, 2, "Пролив Ла-Манш (Кале — Лондон)");
        lisbonPort.connectTo(londonPort, Terrain.OCEAN, 10, "Морской путь Лиссабон — Лондон");
        lisbonPort.connectTo(saoPauloPort, Terrain.OCEAN, 16, "Южный путь Лиссабон — Сан-Паулу");
        londonPort.connectTo(saoPauloPort, Terrain.OCEAN, 30, "Атлантический путь Лондон — Сан-Паулу");

        // СОЗДАНИЕ ПЕРСОНАЖЕЙ

        // Главный герой (стартует в Лиссабоне).
        Person hero = new Person(
                "Робинзон", 30000, 27, LifeStatus.ALIVE,
                Trait.randomSet(),
                Condition.NORMAL,
                lisbon
        );

        Person friendCaptain = new Person(
                "Капитан Смит (друг Робинзона)", 2000, 38, LifeStatus.ALIVE,
                EnumSet.of(Trait.SEAFAN, Trait.HONEST, Trait.GENEROUS),
                Condition.NORMAL,
                lisbonPort
        );

        // Вдова в Лондоне и её поместье
        Person widow = new Person(
                "Вдова капитана", 3000, 42, LifeStatus.ALIVE,
                EnumSet.of(Trait.HONEST, Trait.GENEROUS),
                Condition.NORMAL,
                london
        );
        House widowHouse = new House("Поместье вдовы", london, widow);
        widow.setLocation(widowHouse);

        List<Person> candidates = List.of(widow, friendCaptain);

        // Плантация героя в Сан-Паулу)
        Plantation plantation = new Plantation("Сахарная плантация", saoPaulo, hero, 5);

        // 3. CЮЖЕТ
        System.out.println("=== НАЧАЛО ИСТОРИИ ===");
        System.out.println("Герой: " + hero + " | Черты: " + hero.getTraits() + " | Баланс: " + hero.getBalance() + " монет.");
        System.out.println("Стартовая локация: " + hero.getLocation());

        List<Decision> storyDecisions = List.of(
                new EntrustMoneyDecision(hero, candidates, 10000),
                new ManagePlantationDecision(hero, plantation)
        );

        try {
            for (Decision decision : storyDecisions) {
                decision.run();
            }
            System.out.println("\n=== КОНЕЦ ИСТОРИИ ===");
            System.out.println("Итоговое местоположение героя: " + hero.getLocation() + " | Остаток средств: " + hero.getBalance() + " монет.");

        } catch (ShipCrashedException e) {
            hero.die();
            System.out.println("\n[КОНЕЦ СЦЕНАРИЯ — КОРАБЛЕКРУШЕНИЕ] " + e.getMessage());
        } catch (EatenByWolvesException e) {
            hero.die();
            System.out.println("\n[КОНЕЦ СЦЕНАРИЯ — ВОЛКИ] " + e.getMessage());
        } catch (InsufficientFundsException e) {
            System.out.println("\n[ОСТАНОВКА В ПУТИ — НЕ ХВАТИЛО ДЕНЕГ] " + e.getMessage());
        } catch (NoRouteException e) {
            System.out.println("\n[ОСТАНОВКА В ПУТИ — НЕТ МАРШРУТА] " + e.getMessage());
        }
    }
}
