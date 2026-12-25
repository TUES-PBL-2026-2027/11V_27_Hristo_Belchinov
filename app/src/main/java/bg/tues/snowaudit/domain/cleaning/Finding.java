package bg.tues.snowaudit.domain.cleaning;

/**
 * The result of one suspicion rule that fired for a cleaning record.
 *
 * @param ruleCode    which rule fired, for example "TOO_FAST"
 * @param explanation a human-readable reason shown to the inspector
 */
public record Finding(String ruleCode, String explanation) {

    public Finding {
        if (ruleCode == null || ruleCode.isBlank()) {
            throw new IllegalArgumentException("Rule code must not be blank");
        }
        if (explanation == null || explanation.isBlank()) {
            throw new IllegalArgumentException("Explanation must not be blank");
        }
    }
}
