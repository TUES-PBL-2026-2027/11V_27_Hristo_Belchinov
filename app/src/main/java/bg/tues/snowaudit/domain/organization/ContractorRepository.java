package bg.tues.snowaudit.domain.organization;

import java.util.List;

public interface ContractorRepository {

    List<Contractor> findAll();
}
