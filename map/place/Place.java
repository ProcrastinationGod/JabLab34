package map.place;

import map.Link;
import map.Terrain;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

// Места, являющиеся вершинами графа
public abstract class Place {
    // 1. Поля

    private static int idNext = 1;

    protected final int id;
    protected final String name;
    private final Set<Link> links = new HashSet<>();

    // 2. Конструктор
    public Place(String name) {
        this.id = idNext++;
        this.name = Objects.requireNonNull(name, "Название места не может быть null");
    }

    // 3. Построение графов

    public void connectTo(Place target, Terrain terrain, int duration) {
        Objects.requireNonNull(target, "Целевое место не может быть null");
        connectTo(target, terrain, duration, "Путь " + this.name + "-" + target.name, "Путь " + target.name + "-" + this.name);}

    public void connectTo(Place target, Terrain terrain, int duration, String linkName) {
        connectTo(target, terrain, duration, linkName, linkName);
    }

    private void connectTo(Place target, Terrain terrain, int duration, String nameThere, String nameBack) {
        Objects.requireNonNull(target, "Целевое место не может быть null");
        Objects.requireNonNull(terrain, "Тип местности не может быть null");

        if (this.equals(target)) {
            throw new IllegalArgumentException("Нельзя соединить место с самим собой: " + name);
        }
        if (duration < 0) {
            throw new IllegalArgumentException("Длительность пути не может быть отрицательной: " + duration);
        }

        this.links.add(new Link(this, target, duration, terrain, nameThere));
        target.links.add(new Link(target, this, duration, terrain, nameBack));
    }

    // 4. get

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<Link> getLinks() {
        return Set.copyOf(links);
    }

    // 5. Методы object

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Place place = (Place) o;
        return id == place.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
