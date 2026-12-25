package bg.tues.snowaudit.domain.common;

/**
 * Base type for every error the domain raises on purpose.
 * Callers can catch this one type instead of each concrete error.
 */
public abstract class SnowAuditException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    protected SnowAuditException(String message) {
        super(message);
    }
}
