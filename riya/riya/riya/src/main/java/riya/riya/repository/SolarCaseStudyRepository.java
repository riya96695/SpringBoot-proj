package riya.riya.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import riya.riya.entity.SolarCaseStudy;

public interface SolarCaseStudyRepository extends JpaRepository<SolarCaseStudy, Long> {

    List<SolarCaseStudy> findByPublishedTrueOrderByDisplayOrderAsc();

    List<SolarCaseStudy> findAllByOrderByDisplayOrderAsc();
}
