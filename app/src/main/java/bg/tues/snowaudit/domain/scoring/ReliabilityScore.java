package bg.tues.snowaudit.domain.scoring;

import java.util.OptionalDouble;

/**
 * A reliability score from 0 to 100 and the parts it is made of.
 *
 * @param value           the final score, 0 to 100
 * @param coverage        share of objects that count as cleaned, 0 to 1
 * @param trustworthiness share of records that are not flagged, 0 to 1;
 *                        empty when there were no records to judge
 */
public record ReliabilityScore(int value, double coverage, OptionalDouble trustworthiness) {
}
