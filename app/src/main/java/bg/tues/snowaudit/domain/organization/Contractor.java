package bg.tues.snowaudit.domain.organization;

/** A company paid to clear snow in one or more districts. */
public class Contractor {

    private Long id;
    private String name;

    public Contractor(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Contractor name must not be blank");
        }
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
