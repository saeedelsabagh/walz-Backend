package com.walz.store.push;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.walz.store.order.CustomerOrder;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;
import nl.martijndwars.webpush.Utils;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.charset.StandardCharsets;
import java.security.Security;
import java.util.Base64;

@Service
public class OrderPushService {
 private static final Logger log=LoggerFactory.getLogger(OrderPushService.class);
 private final AdminPushSubscriptionRepository subscriptions;
 private final ObjectMapper mapper;
 @Value("${walz.push.public-key:}") private String publicKey;
 @Value("${walz.push.private-key:}") private String privateKey;
 @Value("${walz.push.subject:mailto:admin@walz-store.com}") private String subject;
 public OrderPushService(AdminPushSubscriptionRepository subscriptions,ObjectMapper mapper){this.subscriptions=subscriptions;this.mapper=mapper;}

 public void notifyNewOrder(CustomerOrder order) {
  if(publicKey.isBlank()||privateKey.isBlank()) return;
  try {
   if(Security.getProvider(BouncyCastleProvider.PROVIDER_NAME)==null)Security.addProvider(new BouncyCastleProvider());
   PushService service=new PushService(publicKey,privateKey,subject);
   String payload=mapper.writeValueAsString(new PushMessage("طلب جديد من " + order.getCustomerName(),"تم استلام الأوردر رقم #"+order.getId(),"/"));
   for(AdminPushSubscription sub:subscriptions.findAll()){
    try {
     byte[] clientKey=Base64.getDecoder().decode(sub.getP256dh());
     byte[] auth=Base64.getDecoder().decode(sub.getAuth());
     var response=service.send(new Notification(sub.getEndpoint(),Utils.loadPublicKey(Base64.getEncoder().encodeToString(clientKey)),auth,payload.getBytes(StandardCharsets.UTF_8)));
     if(response.getStatusLine().getStatusCode()==404||response.getStatusLine().getStatusCode()==410)subscriptions.deleteByEndpoint(sub.getEndpoint());
    } catch(Exception error) { log.warn("Could not deliver an order push notification to one browser subscription",error); }
   }
  } catch(Exception error) { log.warn("Could not send order push notifications; order creation remains successful",error); }
 }
 private record PushMessage(String title,String body,String url){}
}
