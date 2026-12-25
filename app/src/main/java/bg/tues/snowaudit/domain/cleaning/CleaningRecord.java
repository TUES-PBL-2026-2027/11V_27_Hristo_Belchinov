package bg.tues.snowaudit.domain.cleaning;

import bg.tues.snowaudit.domain.tracking.Crew;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A crew's claim that it cleaned an object at a given moment.
 *
 * <p>There are no setters: the status changes only through the methods below,
 * and each of them asks the current {@link bg.tues.snowaudit.domain.cleaning.state.RecordState}
 * whether the change is allowed.
 */
public class CleaningRecord {

    private Long id;
    private CleaningObject object;
    private Crew crew;
    private Instant declaredAt;
    private RecordStatus status;
    private List<Finding> findings = new ArrayList<>();

    public CleaningRecord(CleaningObject object, Crew crew, Instant declaredAt) {
        this.object = Objects.requireNonNull(object, "object");
        this.crew = Objects.requireNonNull(crew, "crew");
        this.declaredAt = Objects.requireNonNull(declaredAt, "declaredAt");
        this.status = RecordStatus.DECLARED;
    }

    /**
     * Stores the results of a verification run and moves to the next status.
     * A rule that already reported this record is not stored twice.
     */
    public void applyFindings(List<Finding> newFindings) {
        Objects.requireNonNull(newFindings, "newFindings");
        // Ask the state first: a closed record must stay untouched.
        RecordStatus next = status.state().afterVerification(!newFindings.isEmpty());
        for (Finding finding : newFindings) {
            if (!hasFindingFrom(finding.ruleCode())) {
                findings.add(finding);
            }
        }
        status = next;
    }

    public void confirmViolation() {
        status = status.state().confirmViolation();
    }

    public void dismiss() {
        status = status.state().dismiss();
    }

    public boolean countsAsCleaned() {
        return status.state().countsAsCleaned();
    }

    public boolean isFinal() {
        return status.state().isFinal();
    }

    private boolean hasFindingFrom(String ruleCode) {
        return findings.stream().anyMatch(f -> f.ruleCode().equals(ruleCode));
    }

    public Long getId() {
        return id;
    }

    public CleaningObject getObject() {
        return object;
    }

    public Crew getCrew() {
        return crew;
    }

    public Instant getDeclaredAt() {
        return declaredAt;
    }

    public RecordStatus getStatus() {
        return status;
    }

    public List<Finding> getFindings() {
        return List.copyOf(findings);
    }
}
