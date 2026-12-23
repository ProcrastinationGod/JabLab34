package person;

import exception.DeadPersonException;
import exception.InsufficientFundsException;
import exception.NoRouteException;
import exception.TravelDangerException;

import finance.Account;
import finance.Ownable;

import map.Link;
import map.Terrain;
import map.place.Place;
import map.place.TransportHub;
import map.travel.Journey;
import map.travel.Movable;
import map.travel.PathFinder;

import person.decision.Decision;

import transport.Transport;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

public class Person implements Movable {

    // 1. Стат поля и вложенные классы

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
            Random rnd = new Random();
            String firstName = FIRST_NAMES[rnd.nextInt(FIRST_NAMES.length)];
            String lastName = LAST_NAMES[rnd.nextInt(LAST_NAMES.length)];
            return firstName + " " + lastName;
        }
    }

    // 2. Поля объекта

    protected final int id;
    protected String name;
    protected Account account;
    protected Set<Ownable> assets = new HashSet<>();

    private int age;
    private Place place;
    private LifeStatus lifeStatus;
    private Set<Trait> traits;
    private Condition condition;
    private Transport transport = null;

    // 3. Конструкторы
    
    public Person(String name, long initialBalance, int age, LifeStatus lifeStatus,
                  Set<Trait> traits, Condition condition, Place place) {
        this.id = nextId++;
        this.name = name;
        this.account = new Account(initialBalance);
        this.age = age;
        this.place = place;
        this.lifeStatus = (lifeStatus != null) ? lifeStatus : LifeStatus.ALIVE;
        this.traits = (traits != null) ? traits : EnumSet.noneOf(Trait.class);
        this.condition = (condition != null) ? condition : Condition.NORMAL;
    }

    public Person(Place place) {
        this(NameGenerator.generate(),50 + RND.nextInt(1951),20 + RND.nextInt(36),LifeStatus.ALIVE,Trait.randomSet(),Condition.NORMAL,place);
        this.condition = Condition.generateRandomCondition(this.traits);
    }

    // 4. Жизненный цикл
    
    public void makeDecision(Decision decision) throws NoRouteException, InsufficientFundsException, TravelDangerException {
        Objects.requireNonNull(decision, "Decision не может быть null");
        if (!isAlive()) {
            throw new DeadPersonException(this.name, "принимать решения");
        }
        decision.run(this);
    }

    public void die() {
        if (!isAlive()) {
            throw new DeadPersonException(name, "умереть дважды.");
        }
        this.lifeStatus = LifeStatus.DEAD;
        System.out.println("  [СМЕРТЬ] " + getName() + " умирает.");
    }

    // 5. Перемещение 
    @Override
    public void moveTo(Place destination)
            throws NoRouteException, InsufficientFundsException, TravelDangerException {
        Objects.requireNonNull(destination, "Place не может быть null");
        if (!isAlive()) {
            throw new DeadPersonException(this.name, "перемещаться");
        }
        if (destination == place) {
            return;
        }
        List<Link> route = PathFinder.findPath(this.place, destination, this);
        System.out.println("  [ПЕРЕМЕЩЕНИЕ] " + this.getName() + " отправляется в "  + place.getName() + "...");
        Journey.start(this, route);
    }

    public void moveTo(Person person) throws NoRouteException, InsufficientFundsException, TravelDangerException {
        Objects.requireNonNull(person, "Person не может быть null");
        if (!isAlive()) {
            throw new DeadPersonException(this.name, "перемещаться");
        }
        Place destination = person.getLocation();
        System.out.println("  [ПЕРЕМЕЩЕНИЕ] " + this.getName() + " отправляется к " + person.getName() + "...");
        moveTo(destination);
    }

    @Override
    public void travelStep(Link path) throws TravelDangerException, InsufficientFundsException {
        Terrain terrain = path.type();
        TransportHub<?> startHub = path.from().getTransportHub();

        if (!canTrasspass(terrain) && startHub != null) {
            Transport transport = startHub.hireTransport(this);
            transport.board(this);

            Journey.start(transport, List.of(path));

            transport.disembark(this);
            TransportHub<?> endHub = path.to().getTransportHub();
            if (endHub != null) {
                endHub.park(transport);
            }
            return;
        }

        System.out.println("  [ПЕРЕМЕЩЕНИЕ] " + this.name + " идёт пешком по маршруту '" + path.name() + "'");
        Journey.runTicks(this, path);
        setLocation(path.to());
    }

    @Override
    public boolean canTrasspass(Terrain terrain) {
        return (terrain.equals(Terrain.CITY_ROAD));
    }

    @Override
    public double getTerrainMultiplier(Terrain terrain) {
        return switch (terrain) {
            case OCEAN -> {
                if (traits.contains(Trait.SEAFAN) || traits.contains(Trait.RISKY)) yield 0.5;
                if (traits.contains(Trait.CAUTIOUS)) yield 6.0;
                yield 3.0;
            }
            case MOUNTAIN_ROAD -> {
                if (traits.contains(Trait.RISKY)) yield 0.7;
                if (traits.contains(Trait.CAUTIOUS)) yield 4.0;
                yield 1.0;
            }
            case CITY_ROAD -> 0.1;
            default -> 1.0;
        };
    }

    @Override
    public void handleDisaster() {
        if (isAlive()) {
            die();
        }
    }

    // 6. Финансы
    public void receiveMoney(long amount) throws InsufficientFundsException {
        account.deposit(amount);
        System.out.println("  [ФИНАНСЫ] " + this.name + " принимает деньги в количестве: " + amount);
    }

    public void takeMoney(long amount) throws InsufficientFundsException {
        account.withdraw(amount);
        System.out.println("  [ФИНАНСЫ] " + this.name + " снимает деньги в количестве: " + amount);
    }

    public void transferMoney(Person receiver, long amount) throws InsufficientFundsException {
        Objects.requireNonNull(receiver, "Получатель не может быть null");
        this.takeMoney(amount);
        receiver.receiveMoney(amount);
    }

    public void addAsset(Ownable asset) {
        Objects.requireNonNull(asset, "Ownable не может быть null");
        assets.add(asset);
    }

    public void removeAsset(Ownable asset) {
        assets.remove(asset);
    }

    // 7. get, set, has, is

    public String getName() {
        return name;
    }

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

    public long getBalance() {
        return account.getBalance();
    }

    public Account getAccount() {
        return account;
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
    
    @Override
    public double getSurvivalSkill() {
        double skill = 0.40;

        skill += condition.getSurvivalSkill();

        for (Trait trait : this.traits) {
            skill += trait.getSurvivalSkill();
        }
        return skill;
    }

    @Override
    public Place getLocation() {
        return place;
    }
    

    @Override
    public void setLocation(Place place) {
        this.place = Objects.requireNonNull(place, "Place не может быть null");;
        System.out.println("  [ПЕРЕМЕЩЕНИЕ] " + this.name + " прибыл в " + place.getName());
    }

    // 8. Методы Object

    @Override
    public String toString() {
        return name + "(" + ((this.isAlive() ? "жив" : "мертв")) + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || this.getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return id == person.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
