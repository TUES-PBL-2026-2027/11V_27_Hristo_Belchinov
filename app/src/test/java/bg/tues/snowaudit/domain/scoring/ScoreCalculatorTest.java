package bg.tues.snowaudit.domain.scoring;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScoreCalculatorTest {

    private final ScoreCalculator calculator = new ScoreCalculator();

    @Test
    void everythingCleanedAndHonest_gives100() {
        ReliabilityScore score = calculator.calculate(new ScoreInput(10, 10, 12, 0));

        assertEquals(100, score.value());
    }

    @Test
    void combinesCoverageAndTrustworthinessEqually() {
        // coverage 8/10 = 0.8, trustworthiness 1 - 2/10 = 0.8 -> 80
        ReliabilityScore score = calculator.calculate(new ScoreInput(10, 8, 10, 2));

        assertEquals(80, score.value());
        assertEquals(0.8, score.coverage(), 1e-9);
        assertEquals(0.8, score.trustworthiness().getAsDouble(), 1e-9);
    }

    @Test
    void lowTrustworthiness_pullsTheScoreDown() {
        // coverage 1.0, trustworthiness 1 - 3/4 = 0.25 -> 62.5 -> 63
        ReliabilityScore score = calculator.calculate(new ScoreInput(4, 4, 4, 3));

        assertEquals(63, score.value());
    }

    @Test
    void withoutRecords_theScoreIsCoverageAlone() {
        ReliabilityScore score = calculator.calculate(new ScoreInput(5, 0, 0, 0));

        assertEquals(0, score.value());
        assertTrue(score.trustworthiness().isEmpty());
    }

    @Test
    void groupWithoutObjects_cannotBeScored() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(new ScoreInput(0, 0, 3, 0)));
    }

    @Test
    void impossibleCounts_areRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ScoreInput(3, 4, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new ScoreInput(3, 1, 2, 5));
        assertThrows(IllegalArgumentException.class, () -> new ScoreInput(-1, 0, 0, 0));
    }
}
