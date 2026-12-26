package bg.tues.snowaudit.domain.scoring;

/**
 * The counts a reliability score is calculated from, for one group (a district or a contractor)
 * and one period.
 *
 * @param totalObjects   objects the group is responsible for
 * @param cleanedObjects objects whose latest record counts as cleaned
 * @param totalRecords   cleaning records in the period
 * @param flaggedRecords records that are suspicious or confirmed violations
 */
public record ScoreInput(int totalObjects, int cleanedObjects, int totalRecords, int flaggedRecords) {

    public ScoreInput {
        if (totalObjects < 0 || cleanedObjects < 0 || totalRecords < 0 || flaggedRecords < 0) {
            throw new IllegalArgumentException("Counts must not be negative");
        }
        if (cleanedObjects > totalObjects) {
            throw new IllegalArgumentException("Cleaned objects cannot exceed total objects");
        }
        if (flaggedRecords > totalRecords) {
            throw new IllegalArgumentException("Flagged records cannot exceed total records");
        }
    }
}
