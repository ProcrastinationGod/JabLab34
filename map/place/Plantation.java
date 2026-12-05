package map.place;

import finance.Ownable;
import person.Person;

import java.util.HashSet;
import java.util.Set;

public class Plantation extends CityObject implements Ownable {
    private Person owner;
    private Set<Person> slaves = new HashSet<>();

    public Plantation(String name, City city, Person owner, int workerCount) {
        super(name, city);
        this.owner = owner;
        if (owner != null) {
            owner.addAsset(this);
        }
        generateSlaves(workerCount);
    }

    // Генерирует рабов
    private void generateSlaves(int count) {
        for (int i = 0; i < count; i++) {
            slaves.add(new Person(this));
        }
    }

    @Override
    public Person getOwner() {
        return owner;
    }

    public void setOwner(Person newOwner) {
        if (this.owner != null) {
            this.owner.removeAsset(this);
        }
        this.owner = newOwner;
        if (newOwner != null) {
            newOwner.addAsset(this);
        }
    }

    public Set<Person> getWorkers() {
        return Set.copyOf(slaves);
    }

    public void freeSlave(Person slave) {
        slaves.remove(slave);
        System.out.println(slave.getName() + " был освобожден от рабства ");
    }

    public int freeSlaves() {
        int count = slaves.size();
        for (Person slave : slaves) {
            System.out.println(slave + " был освобожден от рабства");
        }
        slaves.clear(); // Очищаем множество ПОСЛЕ завершения цикла!
        return count;
    }
}
