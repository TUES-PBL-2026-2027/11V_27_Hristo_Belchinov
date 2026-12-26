package bg.tues.snowaudit.domain.verification;

import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.report.CitizenReport;
import bg.tues.snowaudit.domain.tracking.GpsPoint;

import java.util.List;
import java.util.Objects;

/**
 * Everything the suspicion rules may look at for one cleaning record.
 * It is collected once, so the rules themselves never touch the database.
 *
 * @param record           the record being checked
 * @param pointsNearObject GPS points of the record's crew within
 *                         {@link EvidenceSettings#COVERAGE_RADIUS_METERS} of the object
 *                         and within {@link EvidenceSettings#GPS_TIME_WINDOW} of the declared time
 * @param reportsAfter     citizen reports for the same object created after the declared time
 */
public record EvidenceContext(CleaningRecord record,
                              List<GpsPoint> pointsNearObject,
                              List<CitizenReport> reportsAfter) {

    public EvidenceContext {
        Objects.requireNonNull(record, "record");
        pointsNearObject = List.copyOf(pointsNearObject);
        reportsAfter = List.copyOf(reportsAfter);
    }
}
