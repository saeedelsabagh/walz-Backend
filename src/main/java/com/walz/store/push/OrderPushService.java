package com.walz.store.push;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.walz.store.order.CustomerOrder;
import com.walz.store.review.Review;
import com.walz.store.complaint.Complaint;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executor;

@Service
public class OrderPushService {
 private static final Logger log=LoggerFactory.getLogger(OrderPushService.class);
 private final AdminPushSubscriptionRepository subscriptions;
 private final ObjectMapper mapper;
 private final WebPushSender sender;
 private final Executor executor;
 public OrderPushService(AdminPushSubscriptionRepository subscriptions,ObjectMapper mapper,WebPushSender sender,@Qualifier("adminPushExecutor") Executor executor){
  this.subscriptions=subscriptions;this.mapper=mapper;this.sender=sender;this.executor=executor;
 }
 public void notifyNewOrder(CustomerOrder order){enqueue(new PushMessage("أوردر جديد","تم استلام أوردر رقم #"+order.getId(),"orders",String.valueOf(order.getId())));}
 public void notifyNewReview(Review review){enqueue(new PushMessage("تقييم جديد","وصل تقييم جديد للمراجعة #"+review.getId(),"reviews",String.valueOf(review.getId())));}
 public void notifyNewComplaint(Complaint complaint){enqueue(new PushMessage("شكوى جديدة","وصلت شكوى جديدة #"+complaint.getId(),"complaints",String.valueOf(complaint.getId())));}
 public void notifyTest(){enqueue(new PushMessage("WALZ — إشعار تجريبي","الإشعارات مفعّلة على جهازك.","orders","test-"+System.currentTimeMillis()));}
 private void enqueue(PushMessage message){
  if(!sender.isConfigured())return;
  try{executor.execute(()->deliver(message));}catch(RuntimeException ignored){log.warn("Push queue unavailable; saved application data is unaffected");}
 }
 private void deliver(PushMessage message){
  try{
   byte[] payload=mapper.writeValueAsString(message).getBytes(StandardCharsets.UTF_8);
   for(AdminPushSubscription sub:subscriptions.findAll()){
    try{
     int status=sender.send(sub,payload);
     if(status==404||status==410)subscriptions.delete(sub);
     else if(status<200||status>=300)log.warn("A {} push was not accepted by the push provider",message.type());
    }catch(Exception ignored){log.warn("A {} push could not be delivered",message.type());}
   }
  }catch(Exception ignored){log.warn("Push delivery unavailable; saved application data is unaffected");}
 }
 private record PushMessage(String title,String body,String type,String id){}
}
