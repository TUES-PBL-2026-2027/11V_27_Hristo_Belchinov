package bg.tues.snowaudit.domain.cleaning.state;

import bg.tues.snowaudit.domain.cleaning.RecordStatus;

/**
 * The checks found nothing wrong. The record can still become suspicious
 * if new evidence arrives later, for example citizen reports.
 */
public final class VerifiedState extends AbstractRecordState {

    @Override
    protected RecordStatus status() {
        return RecordStatus.VERIFIED;
    }

    @Override
    public RecordStatus afterVerification(boolean problemsFound) {
        return problemsFound ? RecordStatus.SUSPICIOUS : RecordStatus.VERIFIED;
    }

    @Override
    public boolean countsAsCleaned() {
        return true;
    }
}
