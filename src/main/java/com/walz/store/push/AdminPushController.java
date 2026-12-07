package com.walz.store.push;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import java.util.Base64;
import java.util.Map;
import java.util.Locale;

@RestController @RequestMapping("/api/admin/push-subscriptions")
public class AdminPushController {
 private final AdminPushSubscriptionRepository repository;
 private final WebPushSender sender;
 private final OrderPushService notifications;
 public AdminPushController(AdminPushSubscriptionRepository repository,WebPushSender sender,OrderPushService notifications){this.repository=repository;this.sender=sender;this.notifications=notifications;}
 @GetMapping("/config") public ResponseEntity<Map<String,Object>> config(){
  return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("configured",sender.isConfigured(),"publicKey",sender.publicKey()));
 }
 @Transactional @PostMapping public ResponseEntity<Void> save(@Valid @RequestBody PushSubscriptionRequest request){
  requireConfigured();
  try{
   URI uri=URI.create(request.endpoint());String host=uri.getHost()==null?"":uri.getHost().toLowerCase(Locale.ROOT);
   boolean provider=host.endsWith(".push.apple.com")||host.equals("fcm.googleapis.com")||host.equals("updates.push.services.mozilla.com")||host.endsWith(".notify.windows.com");
   if(!"https".equals(uri.getScheme())||!provider||uri.getUserInfo()!=null||uri.getFragment()!=null||(uri.getPort()!=-1&&uri.getPort()!=443))throw new IllegalArgumentException();
   byte[] clientKey=decode(request.p256dh()),auth=decode(request.auth());
   if(clientKey.length!=65||clientKey[0]!=4||auth.length!=16)throw new IllegalArgumentException();
   String key=Base64.getEncoder().encodeToString(clientKey),canonicalAuth=Base64.getEncoder().encodeToString(auth);
   AdminPushSubscription subscription=repository.findByEndpoint(request.endpoint()).orElseGet(()->new AdminPushSubscription(request.endpoint(),key,canonicalAuth));
   subscription.updateKeys(key,canonicalAuth);repository.save(subscription);
  }catch(IllegalArgumentException ex){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid push subscription");}
  return ResponseEntity.noContent().build();
 }
 @PostMapping("/test") public ResponseEntity<Void> test(){
  requireConfigured();
  if(repository.count()==0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Enable notifications on this device first");
  notifications.notifyTest();return ResponseEntity.accepted().build();
 }
 private void requireConfigured(){if(!sender.isConfigured())throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Mobile notifications are not configured on the server");}
 private static byte[] decode(String value){return Base64.getDecoder().decode(value.replace('-','+').replace('_','/'));}
}
