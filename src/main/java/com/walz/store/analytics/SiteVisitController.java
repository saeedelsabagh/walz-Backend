package com.walz.store.analytics;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DataIntegrityViolationException;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SiteVisitController {
 private final SiteVisitorRepository repository;

 public SiteVisitController(SiteVisitorRepository repository) { this.repository = repository; }

 @PostMapping("/visits")
 public ResponseEntity<Void> recordVisit(@Valid @RequestBody SiteVisitRequest request) {
  if(!repository.existsByBrowserId(request.browserId())) {
   try { repository.save(new SiteVisitor(request.browserId())); }
   catch(DataIntegrityViolationException ignored) { /* Another tab recorded this browser at the same time. */ }
  }
  return ResponseEntity.noContent().build();
 }

 @GetMapping("/admin/analytics/visitors")
 public Map<String, Long> counts() {
  long total = repository.count();
  long today = repository.countByFirstVisitedAtAfter(LocalDate.now().atStartOfDay());
  return Map.of("totalVisits", total, "todayVisits", today);
 }
}
