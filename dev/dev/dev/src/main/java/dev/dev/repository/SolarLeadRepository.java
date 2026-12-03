package dev.dev.repository;

import dev.dev.entity.LeadStage;
import dev.dev.entity.SolarLead;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SolarLeadRepository extends JpaRepository<SolarLead, Long>, JpaSpecificationExecutor<SolarLead> {

    @Override
    @EntityGraph(attributePaths = {"roofEstimate", "roofEstimate.pricingRule"})
    Optional<SolarLead> findById(Long id);

    Optional<SolarLead> findByLeadCode(String leadCode);

    boolean existsByEmailIgnoreCaseAndCreatedAtAfter(String email, LocalDateTime after);

    boolean existsByPhoneAndCreatedAtAfter(String phone, LocalDateTime after);

    long countBySpamFlaggedFalse();

    long countBySpamFlaggedTrue();

    long countByStageAndSpamFlaggedFalse(LeadStage stage);

    List<SolarLead> findAllBySpamFlaggedFalseOrderByCreatedAtDesc();

    List<SolarLead> findTop10BySpamFlaggedFalseOrderByCreatedAtDesc();
}
