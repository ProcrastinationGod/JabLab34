package map.place;

import java.util.HashSet;
import java.util.Set;

import map.Link;
import map.Terrain;

// Места, являются вершиной графа
public abstract class Place {
    private static int idNext = 1;
    protected final int id;
    protected final String name;
    private final Set<Link> links = new HashSet<>();

    public Place(String name) {
        this.name = name;
        this.id = idNext++;
    }

    public void connectTo(Place target, Terrain terrain, int duration) {
        connectTo(target, terrain, duration, "Путь " + name + "-" + target.name,"Дорога " + target.name + "-" + name);
    }

    public void connectTo(Place target, Terrain terrain, int duration, String linkName) {
        connectTo(target, terrain, duration, linkName, linkName);
    }

    private void connectTo(Place target, Terrain terrain, int duration,
                           String nameThere, String nameBack) {
        if (target == this) {
            throw new IllegalArgumentException("Нельзя соединить место с самим собой: " + name);
        }
        if (duration < 0) {
            throw new IllegalArgumentException("Длительность пути не может быть отрицательной");
        }
        this.links.add(new Link(this, target, duration, terrain, nameThere));
        target.links.add(new Link(target, this, duration, terrain, nameBack));
    }

    public Set<Link> getLinks() {
        return Set.copyOf(links);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((Place) o).getId();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    public int getId() {
        return id;
    }

    public String getName() {  
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}