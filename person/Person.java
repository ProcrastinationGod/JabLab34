package person;

import exception.EatenByWolvesException;
import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.ShipCrashedException;

import finance.Account;
import finance.Ownable;

import map.Link;
import map.Terrain;
import map.place.Place;
import map.travel.Journey;
import map.travel.Movable;
import map.travel.PathFinder;

import transport.Transport;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

public class Person implements Movable {
    private static int nextId = 1;
    private static final Random RND = new Random();

    private static final class NameGenerator {

        private static final String[] FIRST_NAMES = {
            "Джек", "Томас", "Уильям", "Генри", "Артур",
            "Жоао", "Педру", "Диогу", "Карлос", "Мануэль",
            "Жан", "Пьер", "Анри", "Луи", "Франсуа"
        };

        private static final String[] LAST_NAMES = {
            "Смит", "Тёрнер", "Морган", "Блэк", "Кук",
            "Силва", "Сантуш", "Феррейра", "Кошта", "Перейра",
            "Дюпон", "Моро", "Лоран", "Бернар", "Леблан"
        };

        public static String generate() {
            String firstName = FIRST_NAMES[RND.nextInt(FIRST_NAMES.length)];
            String lastName = LAST_NAMES[RND.nextInt(LAST_NAMES.length)];
            return firstName + " " + lastName;
        }
    }

    protected final int id;
    protected String name;
    protected Account account;
    private int age;
    private Place place;
    private LifeStatus lifeStatus;
    private Set<Trait> traits;
    private Condition condition;
    private Transport transport = null;
    protected Set<Ownable> assets = new HashSet<>();

    // Основной конструктор (все параметры задаются вручную)
    public Person(String name, long initialBalance, int age, LifeStatus lifeStatus,
                  Set<Trait> traits, Condition condition, Place place) {
        this.id = nextId++;
        this.name = name;
        this.account = new Account(initialBalance);
        this.age = age;
        this.place = place;
        this.lifeStatus = lifeStatus;
        this.traits = traits;
        this.condition =Condition.NORMAL;
    }

    // Автоматический конструктор (генерирует имя, баланс, возраст, черты и состояние)
    public Person(Place place) {
        this(
                NameGenerator.generate(),
                50 + RND.nextInt(1951),
                20 + RND.nextInt(36),
                LifeStatus.ALIVE,
                Trait.randomSet(),
                Condition.NORMAL,
                place
        );
        this.condition = generateRandomCondition(this.traits);
    }

    private static Condition generateRandomCondition(Set<Trait> traits) {
        if (traits.contains(Trait.ALCOHOLIC) && RND.nextDouble() < 0.7) {
            return Condition.DRUNK;
        }
        Condition[] conditions = Condition.values();
        return conditions[RND.nextInt(conditions.length)];
    }

    // Финансовые методы 

    public long getBalance() {
        return account.getBalance();
    }

    public void receiveMoney(long amount) throws InsufficientFundsException{
        account.deposit(amount);
    }

    public void takeMoney(long amount) throws InsufficientFundsException {
        account.withdraw(amount);
    }

    public void transferMoney(Person receiver, long amount) throws InsufficientFundsException {
        this.takeMoney(amount);
        receiver.receiveMoney(amount);
    }

    // Имущество и транспорт

    public void addAsset(Ownable asset) {
        assets.add(asset);
    }

    public void removeAsset(Ownable asset) {
        assets.remove(asset);
    }

    public Account getAccount() {
        return this.account;
    }

    public Set<Ownable> getAssets() {
        return assets;
    }

    public Transport getTransport() {
        return transport;
    }

    public void setTransport(Transport transport) {
        this.transport = transport;
    }

    // Перемещение

    @Override
    public Place getLocation() {
        return place;
    }

    @Override
    public void setLocation(Place place) {
        this.place = place;
    }

    @Override
    public void moveTo(Place destination) throws NoRouteException, ShipCrashedException, InsufficientFundsException, EatenByWolvesException {
        List<Link> route = PathFinder.findPath(this.place, destination, this);
        Journey.start(this, route);
    }

    public void moveTo(Person person) throws NoRouteException, ShipCrashedException, InsufficientFundsException, EatenByWolvesException {
        Place place = person.getLocation();
        moveTo(place);
    }

    @Override
    public boolean canTrasspass(Terrain terrain) {
        return true;
    }

    // Характеристики

    public int getAge() {
        return age;
    }

    public Condition getCondition() {
        return condition;
    }

    public Set<Trait> getTraits() {
        return traits;
    }

    public boolean hasTrait(Trait trait) {
        return traits.contains(trait);
    }

    public boolean isAlive() {
        return lifeStatus == LifeStatus.ALIVE;
    }

    public void die() {
        this.lifeStatus = LifeStatus.DEAD;
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return id == person.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
