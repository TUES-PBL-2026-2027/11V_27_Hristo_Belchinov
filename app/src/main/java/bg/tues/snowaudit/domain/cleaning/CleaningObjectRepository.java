package bg.tues.snowaudit.domain.cleaning;

import java.util.List;
import java.util.Optional;

public interface CleaningObjectRepository {

    Optional<CleaningObject> findById(Long id);

    List<CleaningObject> findByDistrictId(Long districtId);

    /** Objects in all districts the contractor is responsible for. */
    List<CleaningObject> findByContractorId(Long contractorId);
}
