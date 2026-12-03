package riya.riya.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import riya.riya.entity.FaqItem;

public interface FaqItemRepository extends JpaRepository<FaqItem, Long> {

    List<FaqItem> findByPublishedTrueOrderByDisplayOrderAsc();

    List<FaqItem> findAllByOrderByDisplayOrderAsc();
}
