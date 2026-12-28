package bg.tues.snowaudit.domain.cleaning;

import bg.tues.snowaudit.domain.tracking.Crew;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * A crew's claim that it cleaned an object at a given moment.
 *
 * <p>There are no setters: the status changes only through the methods below,
 * and each of them asks the current {@link bg.tues.snowaudit.domain.cleaning.state.RecordState}
 * whether the change is allowed.
 */
@Entity
@Table(name = "cleaning_record")
public class CleaningRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "object_id")
    private CleaningObject object;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "crew_id")
    private Crew crew;
    private Instant declaredAt;
    @Enumerated(EnumType.STRING)
    private RecordStatus status;
    // A set, so Hibernate inserts only new findings instead of rewriting all of them.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "finding", joinColumns = @JoinColumn(name = "record_id"))
    private Set<Finding> findings = new LinkedHashSet<>();

    protected CleaningRecord() {
        // for JPA
    }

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

    public boolean isFlagged() {
        return status.state().isFlagged();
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
