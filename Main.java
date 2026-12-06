import exception.EatenByWolvesException;
import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.ShipCrashedException;
import exception.TravelDangerException;
import map.Terrain;
import map.place.City;
import map.place.House;
import map.place.Plantation;
import map.place.Port;
import map.place.Country;
import person.Condition;
import person.LifeStatus;
import person.Person;
import person.Trait;
import person.decision.EntrustMoneyDecision;
import person.decision.ManagePlantationDecision;

import java.util.EnumSet;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // СОЗДАНИЕ КАРТЫ МИРА

        // Португалия
        Country portugal = new Country("Португалия");
        City lisbon = new City("Лиссабон", portugal);
        Port lisbonPort = new Port("Порт Лиссабона", lisbon);

        // Испания (Мадрид и город у подножия Пиренеев — Памплона)
        Country spain = new Country("Испания");
        City madrid = new City("Мадрид", spain);
        City pamplona = new City("Памплона", spain);

        // Франция (город у гор — Тулуза и портовый город Кале)
        Country france = new Country("Франция");
        City toulouse = new City("Тулуза", france);
        City calais = new City("Кале", france);
        Port calaisPort = new Port("Порт Кале", calais);

        // Англия
        Country england = new Country("Англия");
        City london = new City("Лондон", england);
        Port londonPort = new Port("Порт Лондона", london);

        // Бразилия
        Country brazil = new Country("Бразилия");
        City saoPaulo = new City("Сан-Паулу", brazil);
        Port saoPauloPort = new Port("Порт Сан-Паулу", saoPaulo);

        // Сухопутный путь через Испанию, Пиренеи и Францию:
        lisbon.connectTo(madrid, Terrain.ROAD, 6);
        madrid.connectTo(pamplona, Terrain.ROAD, 4);
        pamplona.connectTo(toulouse, Terrain.MOUNTAIN_ROAD, 6, "Перевал через Пиренеи");
        toulouse.connectTo(calais, Terrain.ROAD, 8);

        // Морские пути (через порты):
        calaisPort.connectTo(londonPort, Terrain.OCEAN, 2, "Пролив Ла-Манш (Кале - Лондон)");
        lisbonPort.connectTo(londonPort, Terrain.OCEAN, 10, "Атлантический океан (Лисабон - Лондон)");
        lisbonPort.connectTo(saoPauloPort, Terrain.OCEAN, 16, "Атлантический океан (Лисабон - Сан-Паулу)");
        londonPort.connectTo(saoPauloPort, Terrain.OCEAN, 30, "Атлантический океан (Лондон - Сан-Паулу)");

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
                "Вдова капитана", 300, 42, LifeStatus.ALIVE,
                EnumSet.of(Trait.HONEST, Trait.GENEROUS),
                Condition.NORMAL,
                london
        );
        House widowHouse = new House("Поместье вдовы", london, widow);
        widow.setLocation(widowHouse);

        List<Person> candidates = List.of(widow, friendCaptain);
        candidates = List.of(widow);

        // Плантация героя в Сан-Паулу
        Plantation brazilPlantation = new Plantation("Сахарная плантация", saoPaulo, hero, 5);

        // Cюжет
        System.out.println("=== НАЧАЛО ИСТОРИИ ===");
        System.out.println("Герой: " + hero + " | Черты: " + hero.getTraits() + " | Баланс: " + hero.getBalance() + " монет.");
        System.out.println("Стартовая локация: " + hero.getLocation());

        try {
            hero.makeDecision(new EntrustMoneyDecision(candidates, 15000));
            hero.makeDecision(new ManagePlantationDecision());
        } catch (ShipCrashedException e) {
            System.out.println("\n[КОНЕЦ СЦЕНАРИЯ - КОРАБЛЕКРУШЕНИЕ] " + e.getMessage());
        } catch (EatenByWolvesException e) {
            System.out.println("\n[КОНЕЦ СЦЕНАРИЯ - ВОЛКИ] " + e.getMessage());
        } catch (TravelDangerException e) {
            System.out.println("\n[КОНЕЦ СЦЕНАРИЯ - КАТАСТРОФА В ПУТИ] " + e.getMessage()); 
        } catch (InsufficientFundsException e) {
            System.out.println("\n[ОСТАНОВКА В ПУТИ - НЕ ХВАТИЛО ДЕНЕГ] " + e.getMessage());
        } catch (NoRouteException e) {
            System.out.println("\n[ОСТАНОВКА В ПУТИ - НЕТ МАРШРУТА] " + e.getMessage());
        } 
    }
}
