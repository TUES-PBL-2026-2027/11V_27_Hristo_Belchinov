package bg.tues.snowaudit.domain.verification;

import java.time.Duration;

/**
 * The limits that decide which evidence belongs to a cleaning record.
 * They are shared by the rules and by the code that collects the evidence,
 * so both always use the same values.
 */
public final class EvidenceSettings {

    /** A GPS point counts as "at the object" if it is this close to it. */
    public static final int COVERAGE_RADIUS_METERS = 25;

    /** GPS points are taken from this long before until this long after the declared time. */
    public static final Duration GPS_TIME_WINDOW = Duration.ofMinutes(30);

    /** Citizen reports this soon after the declared time count against the record. */
    public static final Duration OBSERVATION_WINDOW = Duration.ofHours(2);

    private EvidenceSettings() {
    }
}
