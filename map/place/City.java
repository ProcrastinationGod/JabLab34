package map.place;

import exception.InsufficientFundsException;

import person.Person;
import transport.Cart;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class City extends Place implements TransportHub<Cart> {

    // 1. Поля и константы
    private static final int MIN_CARTS = 3;
    private static final long CART_HIRE_COST = 30;

    private final Country country;
    private final Set<Cart> cartsIn = new HashSet<>();

    // 2. Конструктор
    public City(String name, Country country) {
        super(name);
        this.country = Objects.requireNonNull(country, "Country не может быть null");
    }

    // 3. Геттеры
    public Country getCountry() {
        return country;
    }

    public Set<Cart> getCarts() {
        return Set.copyOf(this.cartsIn);
    }

    @Override
    public TransportHub<Cart> getTransportHub() {
        return this;
    }

    // 4. Реализация интерфейса TransportHub<Cart>
    @Override
    public Class<Cart> getSupportedTransport() {
        return Cart.class;
    }

    @Override
    public Cart hireTransport(Person client) throws InsufficientFundsException {
        ensureTransportAvailable();

        Cart chosenCart = cartsIn.iterator().next();
        Person owner = chosenCart.getOwner();

        if (owner != null && !owner.equals(client)) {
            client.transferMoney(owner, CART_HIRE_COST);
            System.out.println("  [НАЙМ] " + client.getName() + " нанимает карету у возницы " + owner.getName());
        }

        removeTransport(chosenCart);
        return chosenCart;
    }

    @Override
    public void parkTransport(Cart cart) {
        cartsIn.add(cart);
        cart.setLocation(this);
    }

    @Override
    public void removeTransport(Cart cart) {
        cartsIn.remove(cart);
    }

    // 5. Приватные вспомогательные методы
    private void ensureTransportAvailable() {
        while (cartsIn.size() < MIN_CARTS) {
            Person coachman = new Person(this);
            parkTransport(new Cart(this, coachman));
        }
    }

    // 6. Перезапись методов Object
    @Override
    public String toString() {
        return name + " (" + country.getName() + ")";
    }
}