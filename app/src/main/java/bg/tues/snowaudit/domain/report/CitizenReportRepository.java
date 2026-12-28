package bg.tues.snowaudit.domain.report;

import java.time.Instant;
import java.util.List;

public interface CitizenReportRepository {

    CitizenReport save(CitizenReport report);

    /** Reports about an object created between {@code from} and {@code to} (inclusive). */
    List<CitizenReport> findForObjectBetween(Long objectId, Instant from, Instant to);
}
