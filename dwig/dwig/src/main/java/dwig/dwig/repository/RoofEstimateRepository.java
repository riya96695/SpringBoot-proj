package dwig.dwig.repository;

import dwig.dwig.entity.RoofEstimate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoofEstimateRepository extends JpaRepository<RoofEstimate, Long> {

    @Override
    @EntityGraph(attributePaths = "pricingRule")
    Optional<RoofEstimate> findById(Long id);

    @EntityGraph(attributePaths = "pricingRule")
    Optional<RoofEstimate> findByEstimateCode(String estimateCode);

    @EntityGraph(attributePaths = "pricingRule")
    List<RoofEstimate> findTop10ByOrderByCreatedAtDesc();
}
