package com.walz.store.review;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api")
public class ReviewController {
 private final ReviewRepository repository;
 private final com.walz.store.push.OrderPushService notifications;
 public ReviewController(ReviewRepository r,com.walz.store.push.OrderPushService notifications){repository=r;this.notifications=notifications;}
 @GetMapping("/reviews") public List<Review> published(){return repository.findByPublishedTrueOrderByCreatedAtDesc();}
 @PostMapping("/reviews") public Review submit(@Valid @RequestBody ReviewSubmissionRequest request){
  Review review=new Review();review.setCustomerName(request.customerName());review.setGovernorate(request.governorate());
  review.setContent(request.content());review.setRating(request.rating());review.setPublished(false);
  Review saved=repository.save(review);notifications.notifyNewReview(saved);return saved;
 }
 @GetMapping("/admin/reviews") public List<Review> all(){return repository.findAllByOrderByCreatedAtDesc();}
 @PostMapping("/admin/reviews") public Review create(@Valid @RequestBody Review review){review.setPublished(true);return repository.save(review);}
 @PutMapping("/admin/reviews/{id}") public Review update(@PathVariable Long id,@Valid @RequestBody ReviewSubmissionRequest request){
  Review review=repository.findById(id).orElseThrow();review.setCustomerName(request.customerName());review.setGovernorate(request.governorate());
  review.setContent(request.content());review.setRating(request.rating());return repository.save(review);
 }
 @PutMapping("/admin/reviews/{id}/visibility") public Review visibility(@PathVariable Long id,@RequestParam boolean published){
  Review r=repository.findById(id).orElseThrow();r.setPublished(published);return repository.save(r);
 }
 @DeleteMapping("/admin/reviews/{id}") public void delete(@PathVariable Long id){repository.deleteById(id);}
}
