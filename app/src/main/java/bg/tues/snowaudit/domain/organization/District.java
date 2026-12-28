package bg.tues.snowaudit.domain.organization;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.Objects;

/** A district of Sofia. Exactly one contractor is responsible for it. */
@Entity
@Table(name = "district")
public class District {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contractor_id")
    private Contractor contractor;

    protected District() {
        // for JPA
    }

    public District(String name, Contractor contractor) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("District name must not be blank");
        }
        this.name = name;
        this.contractor = Objects.requireNonNull(contractor, "contractor");
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Contractor getContractor() {
        return contractor;
    }
}
