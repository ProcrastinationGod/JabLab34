package map.place;

import finance.Ownable;
import person.Person;

public class House extends CityObject implements Ownable {
    private Person owner;

    public House(String name, City city, Person owner) {
        super(name, city);
        this.owner = owner;
        owner.addAsset(this);
    }

    @Override
    public Person getOwner() {
        return owner;
    }
    
    @Override
    public String toString() {
        return name + " (owner=" + owner.getName() + ")";
    }
}
