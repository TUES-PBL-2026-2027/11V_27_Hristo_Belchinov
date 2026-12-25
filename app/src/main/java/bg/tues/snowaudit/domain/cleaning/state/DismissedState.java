package bg.tues.snowaudit.domain.cleaning.state;

import bg.tues.snowaudit.domain.cleaning.RecordStatus;

/**
 * The inspector found the suspicion unfounded, so the object counts as cleaned.
 * Final: nothing can change it.
 */
public final class DismissedState extends AbstractRecordState {

    @Override
    protected RecordStatus status() {
        return RecordStatus.DISMISSED;
    }

    @Override
    public boolean countsAsCleaned() {
        return true;
    }

    @Override
    public boolean isFinal() {
        return true;
    }
}
