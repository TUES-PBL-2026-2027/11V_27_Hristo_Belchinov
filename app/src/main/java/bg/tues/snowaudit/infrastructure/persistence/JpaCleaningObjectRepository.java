package bg.tues.snowaudit.infrastructure.persistence;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.cleaning.CleaningObjectRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

interface JpaCleaningObjectRepository extends Repository<CleaningObject, Long>, CleaningObjectRepository {

    @Override
    @Query("select o from CleaningObject o where o.district.contractor.id = :contractorId")
    List<CleaningObject> findByContractorId(Long contractorId);
}
