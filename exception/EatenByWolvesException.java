package exception;

public class EatenByWolvesException extends TravelDangerException {
    public EatenByWolvesException(String routeName) {
        super("Путников растерзала стая волков на маршруте '" + routeName + "'");
    }
}
