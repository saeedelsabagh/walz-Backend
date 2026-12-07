package com.walz.store.complaint;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ComplaintController {
 private final ComplaintRepository repository;

 private final com.walz.store.push.OrderPushService notifications;
 public ComplaintController(ComplaintRepository repository,com.walz.store.push.OrderPushService notifications) { this.repository = repository;this.notifications=notifications; }

 @PostMapping("/complaints")
 public Complaint submit(@Valid @RequestBody ComplaintSubmissionRequest request) {
  Complaint saved=repository.save(new Complaint(request.message().trim()));notifications.notifyNewComplaint(saved);return saved;
 }

 @GetMapping("/admin/complaints")
 public List<Complaint> all() { return repository.findAllByOrderByCreatedAtDesc(); }

 @DeleteMapping("/admin/complaints/{id}")
 public void delete(@PathVariable Long id) { repository.deleteById(id); }
}
