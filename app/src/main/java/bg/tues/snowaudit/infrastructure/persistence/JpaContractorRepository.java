package bg.tues.snowaudit.infrastructure.persistence;

import bg.tues.snowaudit.domain.organization.Contractor;
import bg.tues.snowaudit.domain.organization.ContractorRepository;
import org.springframework.data.repository.Repository;

interface JpaContractorRepository extends Repository<Contractor, Long>, ContractorRepository {
}
