package exception;

public class EatenByWolvesException extends Exception {
    public EatenByWolvesException(String routeName) {
        super("На маршруте '" + routeName + "' стая волков загрызла путника!");
    }
}
