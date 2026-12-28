package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.Finding;
import bg.tues.snowaudit.domain.cleaning.ObjectType;
import bg.tues.snowaudit.domain.organization.Contractor;
import bg.tues.snowaudit.domain.organization.District;
import bg.tues.snowaudit.domain.tracking.Crew;
import bg.tues.snowaudit.domain.tracking.CrewType;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

/** Shared objects for the service tests. Ids are set by hand because there is no database here. */
final class ServiceFixtures {

    static final Instant NOW = Instant.parse("2026-12-28T10:00:00Z");
    static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    static final Finding FINDING = new Finding("TEST_RULE", "Тестова находка");

    static final Contractor CONTRACTOR_A = withId(new Contractor("Фирма А (демо)"), 1L);
    static final Contractor CONTRACTOR_B = withId(new Contractor("Фирма Б (демо)"), 2L);
    static final District MLADOST = withId(new District("Младост", CONTRACTOR_A), 1L);
    static final District LYULIN = withId(new District("Люлин", CONTRACTOR_B), 3L);
    static final Crew CREW_A = withId(new Crew("Снегорин А-1", CrewType.SNOWPLOW, CONTRACTOR_A), 1L);

    private ServiceFixtures() {
    }

    static <T> T withId(T entity, Long id) {
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }

    static CleaningObject object(Long id, District district) {
        return withId(new CleaningObject("Обект " + id, ObjectType.BUS_STOP, district), id);
    }

    static CleaningRecord record(CleaningObject object, Instant declaredAt) {
        return new CleaningRecord(object, CREW_A, declaredAt);
    }

    static CleaningRecord verified(CleaningObject object, Instant declaredAt) {
        CleaningRecord record = record(object, declaredAt);
        record.applyFindings(List.of());
        return record;
    }

    static CleaningRecord suspicious(CleaningObject object, Instant declaredAt, Finding... findings) {
        CleaningRecord record = record(object, declaredAt);
        record.applyFindings(findings.length == 0 ? List.of(FINDING) : List.of(findings));
        return record;
    }
}
