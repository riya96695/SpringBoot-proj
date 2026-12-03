package riya.riya.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import riya.riya.entity.SiteContentBlock;

public interface SiteContentBlockRepository extends JpaRepository<SiteContentBlock, Long> {

    Optional<SiteContentBlock> findBySectionKey(String sectionKey);

    List<SiteContentBlock> findAllByOrderByPageGroupAscDisplayOrderAsc();
}
