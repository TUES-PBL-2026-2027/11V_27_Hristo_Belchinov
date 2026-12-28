package bg.tues.snowaudit.infrastructure.config;

import bg.tues.snowaudit.domain.scoring.ScoreCalculator;
import bg.tues.snowaudit.domain.verification.NoGpsCoverageRule;
import bg.tues.snowaudit.domain.verification.ReportsAfterCleaningRule;
import bg.tues.snowaudit.domain.verification.SuspicionRule;
import bg.tues.snowaudit.domain.verification.TooFastRule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Creates the domain objects that Spring should inject. The domain classes stay free of Spring;
 * this is the only place that knows which rules are switched on.
 */
@Configuration
class DomainConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    ScoreCalculator scoreCalculator() {
        return new ScoreCalculator();
    }

    @Bean
    SuspicionRule noGpsCoverageRule() {
        return new NoGpsCoverageRule();
    }

    @Bean
    SuspicionRule tooFastRule() {
        return new TooFastRule();
    }

    @Bean
    SuspicionRule reportsAfterCleaningRule() {
        return new ReportsAfterCleaningRule();
    }
}
