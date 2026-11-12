package com.walz.store.push;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.Base64;
@RestController @RequestMapping("/api/admin/push-subscriptions")
public class AdminPushController {
 private final AdminPushSubscriptionRepository repository;
 public AdminPushController(AdminPushSubscriptionRepository repository){this.repository=repository;}
 @Transactional @PostMapping public ResponseEntity<Void> save(@Valid @RequestBody PushSubscriptionRequest request){
  String key=canonical(request.p256dh()),auth=canonical(request.auth());
  repository.findByEndpoint(request.endpoint()).ifPresent(old->repository.deleteByEndpoint(old.getEndpoint()));
  repository.save(new AdminPushSubscription(request.endpoint(),key,auth)); return ResponseEntity.noContent().build();
 }
 private static String canonical(String value){return Base64.getEncoder().encodeToString(Base64.getUrlDecoder().decode(value));}
}
