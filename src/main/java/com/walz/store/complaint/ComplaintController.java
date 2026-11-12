package com.walz.store.complaint;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ComplaintController {
 private final ComplaintRepository repository;

 public ComplaintController(ComplaintRepository repository) { this.repository = repository; }

 @PostMapping("/complaints")
 public Complaint submit(@Valid @RequestBody ComplaintSubmissionRequest request) {
  return repository.save(new Complaint(request.message().trim()));
 }

 @GetMapping("/admin/complaints")
 public List<Complaint> all() { return repository.findAllByOrderByCreatedAtDesc(); }

 @DeleteMapping("/admin/complaints/{id}")
 public void delete(@PathVariable Long id) { repository.deleteById(id); }
}
