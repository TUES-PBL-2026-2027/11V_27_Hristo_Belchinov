package bg.tues.snowaudit.domain.inspection;

import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;

/** An inspector's decision about one suspicious cleaning record. A record has at most one. */
@Entity
@Table(name = "inspection_decision")
public class InspectionDecision {

    static final int MAX_NOTE_LENGTH = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "record_id", unique = true)
    private CleaningRecord record;

    private Long inspectorId;

    @Enumerated(EnumType.STRING)
    private Decision decision;

    private String note;

    private Instant decidedAt;

    protected InspectionDecision() {
        // for JPA
    }

    /** @param note optional comment, may be null */
    public InspectionDecision(CleaningRecord record, Long inspectorId, Decision decision,
                              String note, Instant decidedAt) {
        if (note != null && note.length() > MAX_NOTE_LENGTH) {
            throw new IllegalArgumentException("Note must be at most " + MAX_NOTE_LENGTH + " characters");
        }
        this.record = Objects.requireNonNull(record, "record");
        this.inspectorId = Objects.requireNonNull(inspectorId, "inspectorId");
        this.decision = Objects.requireNonNull(decision, "decision");
        this.decidedAt = Objects.requireNonNull(decidedAt, "decidedAt");
        this.note = note;
    }

    public Long getId() {
        return id;
    }

    public CleaningRecord getRecord() {
        return record;
    }

    public Long getInspectorId() {
        return inspectorId;
    }

    public Decision getDecision() {
        return decision;
    }

    public String getNote() {
        return note;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }
}
