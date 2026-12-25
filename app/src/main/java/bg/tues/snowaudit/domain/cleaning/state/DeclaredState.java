package bg.tues.snowaudit.domain.cleaning.state;

import bg.tues.snowaudit.domain.cleaning.RecordStatus;

/** The crew has declared the cleaning; nothing has been checked yet. */
public final class DeclaredState extends AbstractRecordState {

    @Override
    protected RecordStatus status() {
        return RecordStatus.DECLARED;
    }

    @Override
    public RecordStatus afterVerification(boolean problemsFound) {
        return problemsFound ? RecordStatus.SUSPICIOUS : RecordStatus.VERIFIED;
    }
}
