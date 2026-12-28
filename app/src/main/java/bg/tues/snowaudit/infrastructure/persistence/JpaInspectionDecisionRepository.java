package bg.tues.snowaudit.infrastructure.persistence;

import bg.tues.snowaudit.domain.inspection.InspectionDecision;
import bg.tues.snowaudit.domain.inspection.InspectionDecisionRepository;
import org.springframework.data.repository.Repository;

interface JpaInspectionDecisionRepository
        extends Repository<InspectionDecision, Long>, InspectionDecisionRepository {
}
