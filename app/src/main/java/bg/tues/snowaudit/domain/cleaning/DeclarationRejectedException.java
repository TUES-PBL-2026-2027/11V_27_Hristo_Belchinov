package bg.tues.snowaudit.domain.cleaning;

import bg.tues.snowaudit.domain.common.SnowAuditException;

/** Thrown when a crew tries to declare a cleaning it is not allowed to declare. */
public class DeclarationRejectedException extends SnowAuditException {

    private static final long serialVersionUID = 1L;

    public DeclarationRejectedException(String reason) {
        super(reason);
    }
}
