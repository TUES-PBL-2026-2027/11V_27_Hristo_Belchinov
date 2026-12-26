package bg.tues.snowaudit.domain.tracking;

import bg.tues.snowaudit.domain.organization.Contractor;

import java.util.Objects;

/** A snowplow or a foot team that belongs to a contractor. */
public class Crew {

    private Long id;
    private String name;
    private CrewType type;
    private Contractor contractor;

    public Crew(String name, CrewType type, Contractor contractor) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Crew name must not be blank");
        }
        this.name = name;
        this.type = Objects.requireNonNull(type, "type");
        this.contractor = Objects.requireNonNull(contractor, "contractor");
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
