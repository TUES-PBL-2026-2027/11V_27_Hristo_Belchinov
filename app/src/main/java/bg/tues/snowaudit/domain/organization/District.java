package bg.tues.snowaudit.domain.organization;

import java.util.Objects;

/** A district of Sofia. Exactly one contractor is responsible for it. */
public class District {

    private Long id;
    private String name;
    private Contractor contractor;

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
