package bg.tues.snowaudit.domain.tracking;

import bg.tues.snowaudit.domain.organization.Contractor;
import bg.tues.snowaudit.domain.organization.District;

import jakarta.persistence.Column;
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

import java.util.Objects;

/** A snowplow or a foot team that belongs to a contractor. */
@Entity
@Table(name = "crew")
public class Crew {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "crew_type")
    private CrewType type;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contractor_id")
    private Contractor contractor;

    protected Crew() {
        // for JPA
    }

    public Crew(String name, CrewType type, Contractor contractor) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Crew name must not be blank");
        }
        this.name = name;
        this.type = Objects.requireNonNull(type, "type");
        this.contractor = Objects.requireNonNull(contractor, "contractor");
    }

    /** A crew may only clean in districts served by its own contractor. */
    public boolean isResponsibleFor(District district) {
        Contractor responsible = district.getContractor();
        return contractor == responsible
                || (contractor.getId() != null && contractor.getId().equals(responsible.getId()));
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public CrewType getType() {
        return type;
    }

    public Contractor getContractor() {
        return contractor;
    }
}
