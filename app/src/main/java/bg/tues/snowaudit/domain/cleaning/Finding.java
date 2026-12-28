package bg.tues.snowaudit.domain.cleaning;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * The result of one suspicion rule that fired for a cleaning record.
 *
 * @param ruleCode    which rule fired, for example "TOO_FAST"
 * @param explanation a human-readable reason shown to the inspector
 */
@Embeddable
public record Finding(@Column(name = "rule_code") String ruleCode,
                      @Column(name = "explanation") String explanation) {

    public Finding {
        if (ruleCode == null || ruleCode.isBlank()) {
            throw new IllegalArgumentException("Rule code must not be blank");
        }
        if (explanation == null || explanation.isBlank()) {
            throw new IllegalArgumentException("Explanation must not be blank");
        }
    }
}
