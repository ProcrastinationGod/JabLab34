package map.place;

import exception.InsufficientFundsException;
import person.Person;
import transport.Cart;

import java.util.HashSet;
import java.util.Set;

public class City extends Place implements TransportHub<Cart> {
    private static final int MIN_CARTS = 3;
    private static final long CART_HIRE_COST = 30;

    private Country country;
    private final Set<Cart> cartsIn = new HashSet<>();

    public City(String name, Country country) {
        super(name);
        this.country = country;
    }

    public Set<Cart> getCarts() {
        return Set.copyOf(this.cartsIn);
    }

    public Country getCountry() {
        return country;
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




    // Нанять повозку в городе
    @Override
    public Cart hireTransport(Person client) throws InsufficientFundsException {
        ensureCartsAvailable();

        Cart chosenCart = cartsIn.iterator().next();

        // Оплачиваем поездку возничему
        Person owner = chosenCart.getOwner();
        
        if (owner != null && !owner.equals(client)) {
            client.transferMoney(owner, CART_HIRE_COST);
        }

        removeTransport(chosenCart);
        return chosenCart;
    }

    // Пополняем город повозками, если их меньше 3
    private void ensureCartsAvailable() {
        while (cartsIn.size() < MIN_CARTS) {
            Person coachman = new Person(this);
            parkTransport(new Cart(this, coachman));
        }
    }

        @Override
    public Class<Cart> getSupportedTransport() {
        return Cart.class;
    }
}
