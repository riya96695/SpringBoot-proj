package priyanka.priyanka.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import priyanka.priyanka.entity.LeadActivity;

public interface LeadActivityRepository extends JpaRepository<LeadActivity, Long> {

    List<LeadActivity> findByLeadIdOrderByCreatedAtDesc(Long leadId);
}
