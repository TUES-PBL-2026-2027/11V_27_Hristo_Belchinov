package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.report.CitizenReport;
import bg.tues.snowaudit.domain.report.CitizenReportRepository;
import bg.tues.snowaudit.domain.tracking.GpsPoint;
import bg.tues.snowaudit.domain.tracking.GpsTrackRepository;
import bg.tues.snowaudit.domain.verification.EvidenceContext;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

import static bg.tues.snowaudit.domain.verification.EvidenceSettings.COVERAGE_RADIUS_METERS;
import static bg.tues.snowaudit.domain.verification.EvidenceSettings.GPS_TIME_WINDOW;
import static bg.tues.snowaudit.domain.verification.EvidenceSettings.OBSERVATION_WINDOW;

/** Loads from the database everything the suspicion rules need for one record. */
@Component
public class EvidenceCollector {

    private final GpsTrackRepository gpsTrack;
    private final CitizenReportRepository reports;

    public EvidenceCollector(GpsTrackRepository gpsTrack, CitizenReportRepository reports) {
        this.gpsTrack = gpsTrack;
        this.reports = reports;
    }

    public EvidenceContext collect(CleaningRecord record) {
        Instant declaredAt = record.getDeclaredAt();
        Long objectId = record.getObject().getId();

        List<GpsPoint> pointsNearObject = gpsTrack.findNearObject(
                record.getCrew().getId(), objectId,
                declaredAt.minus(GPS_TIME_WINDOW), declaredAt.plus(GPS_TIME_WINDOW),
                COVERAGE_RADIUS_METERS);
        List<CitizenReport> reportsAfter = reports.findForObjectBetween(
                objectId, declaredAt, declaredAt.plus(OBSERVATION_WINDOW));

        return new EvidenceContext(record, pointsNearObject, reportsAfter);
    }
}
