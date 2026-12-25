package bg.tues.snowaudit.domain.cleaning;

import bg.tues.snowaudit.domain.cleaning.state.DeclaredState;
import bg.tues.snowaudit.domain.cleaning.state.DismissedState;
import bg.tues.snowaudit.domain.cleaning.state.RecordState;
import bg.tues.snowaudit.domain.cleaning.state.SuspiciousState;
import bg.tues.snowaudit.domain.cleaning.state.VerifiedState;
import bg.tues.snowaudit.domain.cleaning.state.ViolationConfirmedState;

/**
 * The status that is stored in the database (cleaning_record.status).
 * Each status knows the State object that holds its behaviour.
 */
public enum RecordStatus {
    DECLARED(new DeclaredState()),
    VERIFIED(new VerifiedState()),
    SUSPICIOUS(new SuspiciousState()),
    VIOLATION_CONFIRMED(new ViolationConfirmedState()),
    DISMISSED(new DismissedState());

    private final RecordState state;

    RecordStatus(RecordState state) {
        this.state = state;
    }

    public RecordState state() {
        return state;
    }
}
