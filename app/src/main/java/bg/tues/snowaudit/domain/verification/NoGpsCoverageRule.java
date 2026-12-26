package bg.tues.snowaudit.domain.verification;

import bg.tues.snowaudit.domain.cleaning.Finding;

import java.util.Optional;

/** Fires when the crew's GPS shows it was hardly ever near the object: it was probably not there. */
public class NoGpsCoverageRule implements SuspicionRule {

    public static final String CODE = "NO_GPS_COVERAGE";
    static final int MIN_POINTS_NEAR_OBJECT = 3;

    @Override
    public Optional<Finding> evaluate(EvidenceContext evidence) {
        int points = evidence.pointsNearObject().size();
        if (points >= MIN_POINTS_NEAR_OBJECT) {
            return Optional.empty();
        }
        return Optional.of(new Finding(CODE, String.format(
                "Екипът има %d GPS точки на до %d m от обекта в рамките на ±%d мин. от отчета; очакват се поне %d.",
                points,
                EvidenceSettings.COVERAGE_RADIUS_METERS,
                EvidenceSettings.GPS_TIME_WINDOW.toMinutes(),
                MIN_POINTS_NEAR_OBJECT)));
    }
}
