package bg.tues.snowaudit.domain.cleaning.state;

import bg.tues.snowaudit.domain.cleaning.RecordStatus;

/** The inspector confirmed the violation. Final: nothing can change it. */
public final class ViolationConfirmedState extends AbstractRecordState {

    @Override
    protected RecordStatus status() {
        return RecordStatus.VIOLATION_CONFIRMED;
    }

    @Override
    public boolean isFinal() {
        return true;
    }

    @Override
    public boolean isFlagged() {
        return true;
    }
}
