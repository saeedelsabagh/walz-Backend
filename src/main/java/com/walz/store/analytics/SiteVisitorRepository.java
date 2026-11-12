package com.walz.store.analytics;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

public interface SiteVisitorRepository extends JpaRepository<SiteVisitor, Long> {
 boolean existsByBrowserId(String browserId);
 long countByFirstVisitedAtAfter(LocalDateTime startOfDay);
}
