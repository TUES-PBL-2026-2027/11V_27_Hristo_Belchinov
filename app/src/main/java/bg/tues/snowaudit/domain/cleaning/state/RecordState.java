package bg.tues.snowaudit.domain.cleaning.state;

import bg.tues.snowaudit.domain.cleaning.RecordStatus;

/**
 * State pattern: what a cleaning record may do depends on its status.
 * Each transition returns the status the record moves to.
 */
public interface RecordState {

    /** Called after the suspicion rules have run. */
    RecordStatus afterVerification(boolean problemsFound);

    /** The inspector confirms that the record is a violation. */
    RecordStatus confirmViolation();

    /** The inspector decides the suspicion was unfounded. */
    RecordStatus dismiss();

    /** Whether the object counts as cleaned in the reliability score. */
    boolean countsAsCleaned();

    /** Whether the record counts against the crew's honesty in the reliability score. */
    boolean isFlagged();

    /** A final record is closed: no more verification or decisions. */
    boolean isFinal();
}
