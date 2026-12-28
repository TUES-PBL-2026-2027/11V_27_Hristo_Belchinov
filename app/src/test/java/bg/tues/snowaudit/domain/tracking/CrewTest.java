package bg.tues.snowaudit.domain.tracking;

import bg.tues.snowaudit.domain.organization.Contractor;
import bg.tues.snowaudit.domain.organization.District;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrewTest {

    private final Contractor contractorA = new Contractor("Фирма А (демо)");
    private final Contractor contractorB = new Contractor("Фирма Б (демо)");
    private final Crew crew = new Crew("Снегорин А-1", CrewType.SNOWPLOW, contractorA);

    @Test
    void isResponsibleForDistrictsOfItsOwnContractor() {
        assertTrue(crew.isResponsibleFor(new District("Младост", contractorA)));
    }

    @Test
    void isNotResponsibleForDistrictsOfAnotherContractor() {
        assertFalse(crew.isResponsibleFor(new District("Люлин", contractorB)));
    }
}
