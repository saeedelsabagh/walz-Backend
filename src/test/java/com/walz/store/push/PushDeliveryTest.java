package com.walz.store.push;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.walz.store.order.CustomerOrder;
import com.walz.store.review.Review;
import com.walz.store.complaint.Complaint;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.interfaces.*;
import java.security.spec.ECGenParameterSpec;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PushDeliveryTest {
 static String[] keys() throws Exception {
  var generator=KeyPairGenerator.getInstance("EC");generator.initialize(new ECGenParameterSpec("secp256r1"));
  var pair=generator.generateKeyPair();var pub=(ECPublicKey)pair.getPublic();var priv=(ECPrivateKey)pair.getPrivate();
  byte[] publicBytes=new byte[65];publicBytes[0]=4;
  System.arraycopy(fixed(pub.getW().getAffineX()),0,publicBytes,1,32);System.arraycopy(fixed(pub.getW().getAffineY()),0,publicBytes,33,32);
  var encoder=Base64.getUrlEncoder().withoutPadding();return new String[]{encoder.encodeToString(publicBytes),encoder.encodeToString(fixed(priv.getS()))};
 }
 static byte[] fixed(BigInteger value){byte[] out=new byte[32],source=value.toByteArray();int n=Math.min(source.length,32);System.arraycopy(source,source.length-n,out,32-n,n);return out;}
 static AdminPushSubscription subscription(String[] client){return new AdminPushSubscription("https://web.push.apple.com/test-only",Base64.getEncoder().encodeToString(Base64.getUrlDecoder().decode(client[0])),Base64.getEncoder().encodeToString(new byte[16]));}

 @Test void validPairProducesAnEncryptedSafariCompatibleRequestWithoutSendingIt() throws Exception {
  String[] vapid=keys(),client=keys();var sender=new WebPushSender(vapid[0],vapid[1],"mailto:test@example.com");
  assertTrue(sender.isConfigured());assertEquals(vapid[0],sender.publicKey());
  byte[] payload="test notification".getBytes(StandardCharsets.UTF_8);
  var request=sender.prepare(subscription(client),payload);
  assertEquals("aes128gcm",request.getFirstHeader("Content-Encoding").getValue());
  assertNotNull(request.getFirstHeader("Authorization"));
  assertFalse(Arrays.equals(payload,request.getEntity().getContent().readAllBytes()));
 }
 @Test void missingOrMismatchedKeyPairIsReportedAsUnconfigured() throws Exception {
  String[] a=keys(),b=keys();assertFalse(new WebPushSender("","","mailto:test@example.com").isConfigured());
  var invalid=new WebPushSender(a[0],b[1],"mailto:test@example.com");assertFalse(invalid.isConfigured());assertEquals("",invalid.publicKey());
 }
 @Test void allThreeEventsCarryTheRightTabWithoutCustomerDetails() throws Exception {
  var repository=mock(AdminPushSubscriptionRepository.class);var sender=mock(WebPushSender.class);var mapper=new ObjectMapper();
  when(sender.isConfigured()).thenReturn(true);var sub=subscription(keys());when(repository.findAll()).thenReturn(List.of(sub));when(sender.send(eq(sub),any())).thenReturn(201);
  var service=new OrderPushService(repository,mapper,sender,Runnable::run);
  CustomerOrder order=new CustomerOrder();order.setId(11L);order.setCustomerName("PRIVATE CUSTOMER NAME");
  Review review=new Review();ReflectionTestUtils.setField(review,"id",12L);
  Complaint complaint=new Complaint("PRIVATE COMPLAINT TEXT");ReflectionTestUtils.setField(complaint,"id",13L);
  service.notifyNewOrder(order);service.notifyNewReview(review);service.notifyNewComplaint(complaint);
  var captured=org.mockito.ArgumentCaptor.forClass(byte[].class);verify(sender,times(3)).send(eq(sub),captured.capture());
  var payloads=captured.getAllValues();assertEquals(List.of("orders","reviews","complaints"),payloads.stream().map(bytes->{try{return mapper.readTree(bytes).get("type").asText();}catch(Exception e){throw new RuntimeException(e);}}).toList());
  for(byte[] bytes:payloads)assertFalse(new String(bytes,StandardCharsets.UTF_8).contains("PRIVATE"));
 }
 @Test void providerFailureDoesNotBreakEventsAndExpiredSubscriptionsAreRemoved() throws Exception {
  var repository=mock(AdminPushSubscriptionRepository.class);var sender=mock(WebPushSender.class);when(sender.isConfigured()).thenReturn(true);
  var stale=subscription(keys());var broken=subscription(keys());when(repository.findAll()).thenReturn(List.of(stale,broken));
  when(sender.send(eq(stale),any())).thenReturn(410);when(sender.send(eq(broken),any())).thenThrow(new java.io.IOException("test failure"));
  var service=new OrderPushService(repository,new ObjectMapper(),sender,Runnable::run);
  assertDoesNotThrow(service::notifyTest);verify(repository).delete(stale);verify(repository,never()).delete(broken);
 }
 @Test void disabledConfigurationAndFullQueueDoNotFailApplicationRequests(){
  var repository=mock(AdminPushSubscriptionRepository.class);var sender=mock(WebPushSender.class);var executor=mock(Executor.class);
  var service=new OrderPushService(repository,new ObjectMapper(),sender,executor);assertDoesNotThrow(service::notifyTest);verifyNoInteractions(executor,repository);
  when(sender.isConfigured()).thenReturn(true);doThrow(new RejectedExecutionException()).when(executor).execute(any());assertDoesNotThrow(service::notifyTest);
 }
}
