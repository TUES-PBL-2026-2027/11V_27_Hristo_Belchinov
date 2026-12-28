package bg.tues.snowaudit.domain.cleaning;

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

/**
 * A street segment, bus stop or sidewalk that has to be cleaned.
 * Its geometry stays in the database (column geom): only PostGIS queries use it.
 */
@Entity
@Table(name = "cleaning_object")
public class CleaningObject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "object_type")
    private ObjectType type;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "district_id")
    private District district;

    protected CleaningObject() {
        // for JPA
    }

    public CleaningObject(String name, ObjectType type, District district) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Object name must not be blank");
        }
        this.name = name;
        this.type = Objects.requireNonNull(type, "type");
        this.district = Objects.requireNonNull(district, "district");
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

    public District getDistrict() {
        return district;
    }
}
