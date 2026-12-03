package dwig.dwig.repository;

import dwig.dwig.entity.PricingRule;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {

    Optional<PricingRule> findFirstByRegionIgnoreCaseAndActiveTrueOrderByUpdatedAtDesc(String region);

    Optional<PricingRule> findFirstByActiveTrueOrderByUpdatedAtDesc();
}
