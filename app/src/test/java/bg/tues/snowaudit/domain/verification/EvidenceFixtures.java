package bg.tues.snowaudit.domain.verification;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.ObjectType;
import bg.tues.snowaudit.domain.organization.Contractor;
import bg.tues.snowaudit.domain.organization.District;
import bg.tues.snowaudit.domain.report.CitizenReport;
import bg.tues.snowaudit.domain.report.ReportType;
import bg.tues.snowaudit.domain.tracking.Crew;
import bg.tues.snowaudit.domain.tracking.CrewType;
import bg.tues.snowaudit.domain.tracking.GpsPoint;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

/** Builds records, GPS points and reports for the rule tests. */
final class EvidenceFixtures {

    static final Instant DECLARED_AT = Instant.parse("2026-12-26T08:00:00Z");

    private static final Contractor CONTRACTOR = new Contractor("Фирма А (демо)");
    private static final CleaningObject STOP = new CleaningObject("Младост – спирка 1", ObjectType.BUS_STOP,
            new District("Младост", CONTRACTOR));

    private EvidenceFixtures() {
    }

    static CleaningRecord record(CrewType crewType) {
        return new CleaningRecord(STOP, new Crew("Екип", crewType, CONTRACTOR), DECLARED_AT);
    }

    static List<GpsPoint> pointsWithSpeeds(CleaningRecord record, double... speeds) {
        return Arrays.stream(speeds)
                .mapToObj(speed -> new GpsPoint(record.getCrew(), DECLARED_AT, 42.6505, 23.3741, speed))
                .toList();
    }

    static CitizenReport report(long reporterId, Duration afterDeclaration) {
        return new CitizenReport(STOP, reporterId, ReportType.UNCLEANED, null, null,
                DECLARED_AT.plus(afterDeclaration));
    }

    static EvidenceContext evidence(CleaningRecord record, List<GpsPoint> points, List<CitizenReport> reports) {
        return new EvidenceContext(record, points, reports);
    }
}
