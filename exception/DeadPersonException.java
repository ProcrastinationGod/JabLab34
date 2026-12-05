package exception;

public class DeadPersonException extends RuntimeException {
    private final String personName;
    private final String action;

    public DeadPersonException(String personName, String action) {
        super();
        this.personName = personName;   
        this.action = action;
    }

    @Override
    public String getMessage() {
        return personName + " мёртв и не может " + action;
    }
}