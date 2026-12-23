package map.place;

import finance.Ownable;
import person.Person;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Plantation extends CityObject implements Ownable {

    // 1. Поля
    private Person owner;
    private final Set<Person> slaves = new HashSet<>();

    // 2. Конструктор
    public Plantation(String name, City city, Person owner, int workerCount) {
        super(name, city);
        if (workerCount < 0) {
            throw new IllegalArgumentException("Количество работников не может быть отрицательным: " + workerCount);
        }
        this.owner = Objects.requireNonNull(owner);
        owner.addAsset(this);
        generateSlaves(workerCount);
    }

    // 3. Геттеры
    @Override
    public Person getOwner() {
        return owner;
    }

    public void setOwner(Person newOwner) {
        this.owner.removeAsset(this);
        this.owner = Objects.requireNonNull(newOwner);
        newOwner.addAsset(this);
    }

    public Set<Person> getSlaves() {
        return Set.copyOf(slaves);
    }

    // 4. Действия с работниками
    public int countSlaves() {
        return slaves.size();
    }

    public void freeSlave(Person slave) {
        if (slave != null && slaves.remove(slave)) {
            System.out.println("  [ПЛАНТАЦИЯ] " + slave.getName() + " был освобожден от рабства");
        }
    }

    public void freeSlaves() {
        for (Person slave : Set.copyOf(slaves)) {
            this.freeSlave(slave);
        }
    }

    // 5. Приватные вспомогательные методы
    private void generateSlaves(int count) {
        for (int i = 0; i < count; i++) {
            slaves.add(new Person(this));
        }
    }

    // 6. Методы Object
    public String toString() {
        return name + "(owner=" + owner.getName() + ", slavesAmount=" + countSlaves() + ")";
    }
}
