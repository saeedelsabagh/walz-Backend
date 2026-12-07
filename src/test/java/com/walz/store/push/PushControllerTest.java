package com.walz.store.push;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.walz.store.common.ApiExceptionHandler;
import com.walz.store.review.*;
import com.walz.store.complaint.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PushControllerTest {
 @Test void subscriptionValidationAndUpsertUseTheExistingTable() throws Exception {
  var repo=mock(AdminPushSubscriptionRepository.class);var sender=mock(WebPushSender.class);when(sender.isConfigured()).thenReturn(true);
  var notifications=mock(OrderPushService.class);var mvc=MockMvcBuilders.standaloneSetup(new AdminPushController(repo,sender,notifications)).setControllerAdvice(new ApiExceptionHandler()).build();
  String[] client=PushDeliveryTest.keys();var sub=PushDeliveryTest.subscription(client);when(repo.findByEndpoint(sub.getEndpoint())).thenReturn(java.util.Optional.of(sub));
  var body=new ObjectMapper().writeValueAsString(new PushSubscriptionRequest(sub.getEndpoint(),sub.getP256dh(),sub.getAuth()));
  mvc.perform(post("/api/admin/push-subscriptions").contentType("application/json").content(body)).andExpect(status().isNoContent());verify(repo).save(sub);
  mvc.perform(post("/api/admin/push-subscriptions").contentType("application/json").content(body.replace("https://web.push.apple.com/test-only","http://127.0.0.1/internal"))).andExpect(status().isBadRequest());
 }
 @Test void customerReviewAndComplaintTriggerNotificationsOnlyAfterSaving() throws Exception {
  var reviews=mock(ReviewRepository.class);var complaints=mock(ComplaintRepository.class);var notifications=mock(OrderPushService.class);
  when(reviews.save(any())).thenAnswer(i->i.getArgument(0));when(complaints.save(any())).thenAnswer(i->i.getArgument(0));
  var mvc=MockMvcBuilders.standaloneSetup(new ReviewController(reviews,notifications),new ComplaintController(complaints,notifications)).setControllerAdvice(new ApiExceptionHandler()).build();
  mvc.perform(post("/api/reviews").contentType("application/json").content("{\"customerName\":\"Test\",\"governorate\":\"Cairo\",\"content\":\"Nice product\",\"rating\":5}"))
   .andExpect(status().isOk()).andExpect(jsonPath("$.published").value(false));
  mvc.perform(post("/api/complaints").contentType("application/json").content("{\"message\":\"Test complaint\"}")).andExpect(status().isOk());
  var ordered=inOrder(reviews,complaints,notifications);ordered.verify(reviews).save(any());ordered.verify(notifications).notifyNewReview(any());ordered.verify(complaints).save(any());ordered.verify(notifications).notifyNewComplaint(any());
 }
}
