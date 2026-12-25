package bg.tues.snowaudit.domain.cleaning;

/** Kinds of places a crew can clean. Matches the CHECK constraint on cleaning_object.object_type. */
public enum ObjectType {
    STREET_SEGMENT,
    BUS_STOP,
    SIDEWALK
}
