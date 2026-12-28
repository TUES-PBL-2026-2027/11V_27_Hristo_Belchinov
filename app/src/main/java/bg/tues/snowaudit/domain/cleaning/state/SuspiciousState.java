package bg.tues.snowaudit.domain.cleaning.state;

import bg.tues.snowaudit.domain.cleaning.RecordStatus;

/**
 * At least one rule found a problem. The record waits for an inspector,
 * and further verification can only add findings, never clear them.
 */
public final class SuspiciousState extends AbstractRecordState {

    @Override
    protected RecordStatus status() {
        return RecordStatus.SUSPICIOUS;
    }

    @Override
    public RecordStatus afterVerification(boolean problemsFound) {
        return RecordStatus.SUSPICIOUS;
    }

    @Override
    public RecordStatus confirmViolation() {
        return RecordStatus.VIOLATION_CONFIRMED;
    }

    @Override
    public RecordStatus dismiss() {
        return RecordStatus.DISMISSED;
    }

    @Override
    public boolean isFlagged() {
        return true;
    }
}
