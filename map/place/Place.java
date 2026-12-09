package map.place;

import map.Link;
import map.Terrain;

import java.util.EnumSet;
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
    protected final EnumSet<Terrain> supportedConnections = EnumSet.of(
        Terrain.CITY_ROAD,
        Terrain.ROAD,
        Terrain.MOUNTAIN_ROAD
    );

    // 2. Конструктор
    public Place(String name) {
        this.id = idNext++;
        this.name = Objects.requireNonNull(name, "Имя места не может быть null");
    }

    // 3. Построение и настройка графа
    public boolean canConnectBy(Terrain terrain) {
        return supportedConnections.contains(terrain);
    }

    protected void addSupportedConnection(Terrain terrain) {
        supportedConnections.add(Objects.requireNonNull(terrain, "Тип местности не может быть null"));
    }

    public void connectTo(Place target, Terrain terrain, int duration) {
        Objects.requireNonNull(target, "Целевое место не может быть null");
        connectTo( target, terrain, duration, "Путь " + this.name + "-" + target.name, "Путь " + target.name + "-" + this.name);
    }

    public void connectTo(Place target, Terrain terrain, int duration, String linkName) {
        connectTo(target, terrain, duration, linkName, linkName);
    }

    private void connectTo(Place target, Terrain terrain, int duration, String nameThere, String nameBack) {
        Objects.requireNonNull(target, "Целевое место не может быть null");
        Objects.requireNonNull(terrain, "Тип местности не может быть null");

        if (!this.canConnectBy(terrain) || !target.canConnectBy(terrain)) {
            throw new IllegalArgumentException("Нельзя соединить '" + this.name + "' и '" + target.getName() + "' типом местности " + terrain);
        }
        if (this.equals(target)) {
            throw new IllegalArgumentException("Нельзя соединить место с самим собой: " + name);
        }
        if (duration < 0) {
            throw new IllegalArgumentException("Длительность пути не может быть отрицательной: " + duration);
        }

        this.links.add(new Link(this, target, duration, terrain, nameThere));
        target.links.add(new Link(target, this, duration, terrain, nameBack));
    }

    // 4. Геттеры
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<Link> getLinks() {
        return Set.copyOf(links);
    }

    public TransportHub<?> getTransportHub() {
        return null;
    }

    // 5. Методы Object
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