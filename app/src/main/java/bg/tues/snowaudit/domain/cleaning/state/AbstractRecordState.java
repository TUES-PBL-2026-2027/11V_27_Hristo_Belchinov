package bg.tues.snowaudit.domain.cleaning.state;

import bg.tues.snowaudit.domain.cleaning.InvalidTransitionException;
import bg.tues.snowaudit.domain.cleaning.RecordStatus;

/**
 * Refuses every transition by default.
 * A concrete state overrides only the transitions it allows,
 * so a forgotten case fails loudly instead of silently doing something wrong.
 */
public abstract class AbstractRecordState implements RecordState {

    /** The status this state belongs to, used in error messages. */
    protected abstract RecordStatus status();

    @Override
    public RecordStatus afterVerification(boolean problemsFound) {
        throw new InvalidTransitionException(status(), "verify");
    }

    @Override
    public RecordStatus confirmViolation() {
        throw new InvalidTransitionException(status(), "confirm a violation on");
    }

    @Override
    public RecordStatus dismiss() {
        throw new InvalidTransitionException(status(), "dismiss");
    }

    @Override
    public boolean countsAsCleaned() {
        return false;
    }

    @Override
    public boolean isFlagged() {
        return false;
    }

    @Override
    public boolean isFinal() {
        return false;
    }
}
