package bg.tues.snowaudit.domain.verification;

import bg.tues.snowaudit.domain.cleaning.Finding;
import bg.tues.snowaudit.domain.tracking.CrewType;
import bg.tues.snowaudit.domain.tracking.GpsPoint;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Fires when the crew drove past the object faster than real cleaning allows.
 * The median speed is used instead of the average, so one fast point does not decide alone.
 */
public class TooFastRule implements SuspicionRule {

    public static final String CODE = "TOO_FAST";

    @Override
    public Optional<Finding> evaluate(EvidenceContext evidence) {
        List<GpsPoint> points = evidence.pointsNearObject();
        if (points.isEmpty()) {
            // No data near the object: NoGpsCoverageRule reports that case.
            return Optional.empty();
        }
        CrewType crewType = evidence.record().getCrew().getType();
        double median = medianSpeed(points);
        if (median <= crewType.maxWorkingSpeedKmh()) {
            return Optional.empty();
        }
        return Optional.of(new Finding(CODE, String.format(Locale.ROOT,
                "Медианна скорост край обекта %.1f km/h при максимум %.1f km/h за екип от вид %s.",
                median, crewType.maxWorkingSpeedKmh(), crewType)));
    }

    static double medianSpeed(List<GpsPoint> points) {
        double[] speeds = points.stream().mapToDouble(GpsPoint::getSpeedKmh).sorted().toArray();
        int middle = speeds.length / 2;
        return speeds.length % 2 == 1
                ? speeds[middle]
                : (speeds[middle - 1] + speeds[middle]) / 2;
    }
}
