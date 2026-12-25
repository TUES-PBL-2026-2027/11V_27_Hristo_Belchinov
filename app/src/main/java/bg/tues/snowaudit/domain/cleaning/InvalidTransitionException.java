package bg.tues.snowaudit.domain.cleaning;

import bg.tues.snowaudit.domain.common.SnowAuditException;

/**
 * Thrown when an action is not allowed in the record's current status,
 * for example confirming a violation on a record that is not suspicious.
 */
public class InvalidTransitionException extends SnowAuditException {

    private static final long serialVersionUID = 1L;

    public InvalidTransitionException(RecordStatus from, String action) {
        super("Cannot " + action + " a cleaning record with status " + from);
    }
}
