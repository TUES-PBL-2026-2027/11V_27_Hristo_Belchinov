package bg.tues.snowaudit.domain.cleaning;

import java.util.Objects;

/** A street segment, bus stop or sidewalk that has to be cleaned. */
public class CleaningObject {

    private Long id;
    private String name;
    private ObjectType type;

    public CleaningObject(String name, ObjectType type) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Object name must not be blank");
        }
        this.name = name;
        this.type = Objects.requireNonNull(type, "type");
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ObjectType getType() {
        return type;
    }
}
