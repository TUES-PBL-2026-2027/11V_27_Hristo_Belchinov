package bg.tues.snowaudit.domain.scoring;

import java.util.OptionalDouble;

/**
 * Turns the counts of a district or contractor into a score from 0 to 100:
 * half coverage (how much is cleaned) and half trustworthiness (how many reports are honest).
 */
public class ScoreCalculator {

    static final double COVERAGE_WEIGHT = 0.5;
    static final double TRUSTWORTHINESS_WEIGHT = 0.5;

    public ReliabilityScore calculate(ScoreInput input) {
        if (input.totalObjects() == 0) {
            throw new IllegalArgumentException("A group without objects cannot be scored");
        }
        double coverage = (double) input.cleanedObjects() / input.totalObjects();

        if (input.totalRecords() == 0) {
            // Nothing was declared, so honesty cannot be judged: the score is coverage alone.
            return new ReliabilityScore(toPoints(coverage), coverage, OptionalDouble.empty());
        }
        double trustworthiness = 1.0 - (double) input.flaggedRecords() / input.totalRecords();
        double weighted = COVERAGE_WEIGHT * coverage + TRUSTWORTHINESS_WEIGHT * trustworthiness;
        return new ReliabilityScore(toPoints(weighted), coverage, OptionalDouble.of(trustworthiness));
    }

    private static int toPoints(double share) {
        return (int) Math.round(share * 100);
    }
}
