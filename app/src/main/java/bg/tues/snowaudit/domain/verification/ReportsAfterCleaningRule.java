package bg.tues.snowaudit.domain.verification;

import bg.tues.snowaudit.domain.cleaning.Finding;
import bg.tues.snowaudit.domain.report.CitizenReport;

import java.time.Instant;
import java.util.Optional;

/**
 * Fires when several different citizens report the object soon after it was declared clean.
 * Reporters are counted once each, so one person cannot make a record suspicious alone.
 */
public class ReportsAfterCleaningRule implements SuspicionRule {

    public static final String CODE = "REPORTS_AFTER_CLEANING";
    static final int MIN_DISTINCT_REPORTERS = 3;

    @Override
    public Optional<Finding> evaluate(EvidenceContext evidence) {
        Instant declaredAt = evidence.record().getDeclaredAt();
        Instant windowEnd = declaredAt.plus(EvidenceSettings.OBSERVATION_WINDOW);

        long reporters = evidence.reportsAfter().stream()
                .filter(report -> isWithin(report.getCreatedAt(), declaredAt, windowEnd))
                .map(CitizenReport::getReporterId)
                .distinct()
                .count();

        if (reporters < MIN_DISTINCT_REPORTERS) {
            return Optional.empty();
        }
        return Optional.of(new Finding(CODE, String.format(
                "%d различни граждани са подали сигнал за обекта до %d ч. след отчета.",
                reporters, EvidenceSettings.OBSERVATION_WINDOW.toHours())));
    }

    /** After the declared time and no later than the end of the window. */
    private static boolean isWithin(Instant moment, Instant start, Instant end) {
        return moment.isAfter(start) && !moment.isAfter(end);
    }
}
