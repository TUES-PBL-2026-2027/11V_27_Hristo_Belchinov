package bg.tues.snowaudit.domain.verification;

import bg.tues.snowaudit.domain.cleaning.Finding;

import java.util.Optional;

/**
 * Strategy pattern: one way of spotting a dishonest cleaning record.
 *
 * <p>Contract shared by every rule, so any rule can replace another:
 * return a finding when the rule detects a problem, and {@link Optional#empty()}
 * when it does not, including when there is not enough data to decide.
 * A rule never throws because evidence is missing.
 */
public interface SuspicionRule {

    Optional<Finding> evaluate(EvidenceContext evidence);
}
