package bg.tues.snowaudit.infrastructure.persistence;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.report.CitizenReport;
import bg.tues.snowaudit.domain.report.CitizenReportRepository;
import bg.tues.snowaudit.domain.report.ReportType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CitizenReportRepositoryTest extends PostgisIntegrationTest {

    private static final Instant FROM = Instant.parse("2026-12-28T08:00:00Z");
    private static final Instant TO = Instant.parse("2026-12-28T10:00:00Z");

    @Autowired
    private CitizenReportRepository reports;

    @Test
    void findForObjectBetween_includesBothEnds_andIgnoresOtherObjects() {
        CleaningObject stop = object("Младост – спирка 1");
        CleaningObject otherStop = object("Люлин – спирка 1");
        Long citizen = newCitizenId();
        CitizenReport atStart = reports.save(report(stop, citizen, FROM));
        CitizenReport atEnd = reports.save(report(stop, citizen, TO));
        reports.save(report(stop, citizen, TO.plusSeconds(1)));
        reports.save(report(otherStop, citizen, FROM.plusSeconds(60)));
        flushAndClear();

        List<CitizenReport> found = reports.findForObjectBetween(stop.getId(), FROM, TO);

        assertEquals(List.of(atStart.getId(), atEnd.getId()), found.stream().map(CitizenReport::getId).toList());
    }

    private static CitizenReport report(CleaningObject object, Long reporterId, Instant createdAt) {
        return new CitizenReport(object, reporterId, ReportType.UNCLEANED, null, null, createdAt);
    }
}
