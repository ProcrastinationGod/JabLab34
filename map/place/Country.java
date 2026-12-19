package map.place;

public class Country {
    private static int idNext = 1;
    
    private String name;
    private int id;

    public Country(String name) {
        this.name = name;
        this.id = idNext++;
    }

    // Геттеры

    public String getName() {
        return this.name;
    }

    public int getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return this.name + "(id=" + id + ")";
    }

    @Override
    public boolean equals(Object o) {
        return (this == o);
    }
}
