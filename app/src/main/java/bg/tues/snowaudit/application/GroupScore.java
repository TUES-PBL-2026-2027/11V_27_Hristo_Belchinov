package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.scoring.ReliabilityScore;

/** The score of one district or one contractor. */
public record GroupScore(Long id, String name, ReliabilityScore score) {
}
