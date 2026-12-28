package bg.tues.snowaudit.infrastructure.persistence;

import bg.tues.snowaudit.domain.cleaning.CleaningObjectRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CleaningObjectRepositoryTest extends PostgisIntegrationTest {

    @Autowired
    private CleaningObjectRepository objects;

    @Test
    void contractorOwnsTheObjectsOfAllItsDistricts() {
        // Demo data: Фирма А serves Младост and Оборище, 3 objects each.
        Long contractorA = crew("Снегорин А-1").getContractor().getId();

        assertEquals(6, objects.findByContractorId(contractorA).size());
    }

    @Test
    void districtHasItsOwnObjects() {
        Long mladost = object("Младост – спирка 1").getDistrict().getId();

        assertEquals(3, objects.findByDistrictId(mladost).size());
    }
}
