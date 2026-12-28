package bg.tues.snowaudit.domain.common;

/** Thrown when something is looked up by id and does not exist. */
public class NotFoundException extends SnowAuditException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String what, Long id) {
        super(what + " with id " + id + " does not exist");
    }
}
