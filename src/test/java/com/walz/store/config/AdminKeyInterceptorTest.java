package com.walz.store.config;

import com.walz.store.admin.AdminCredentialService;
import com.walz.store.admin.AdminCredential;
import com.walz.store.admin.AdminCredentialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminKeyInterceptorTest {
 private AdminKeyInterceptor interceptor;

 @BeforeEach
 void setUp(){
  AdminCredentialService credentials=mock(AdminCredentialService.class);
  when(credentials.matches("test-admin-key")).thenReturn(true);
  interceptor=new AdminKeyInterceptor(credentials);
 }

 @Test
 void rejectsEveryAdminApiWithoutAValidKey() throws Exception {
  String[] paths={"/api/admin/orders","/api/admin/orders/1/status","/api/admin/products","/api/admin/reviews","/api/admin/reviews/1/visibility"};
  for(String path:paths){
   MockHttpServletRequest request=request(path,"192.0.2."+(paths.length+java.util.Arrays.asList(paths).indexOf(path)));
   MockHttpServletResponse response=new MockHttpServletResponse();
   assertFalse(interceptor.preHandle(request,response,new Object()),path);
   assertEquals(401,response.getStatus(),path);
  }
 }

 @Test
 void allowsCorrectAdminKey() throws Exception {
  MockHttpServletRequest request=request("/api/admin/orders","192.0.2.20");
  request.addHeader("X-Admin-Key","test-admin-key");
  assertTrue(interceptor.preHandle(request,new MockHttpServletResponse(),new Object()));
 }

 @Test
 void alteredRawUrisAndNonPreflightOptionsCannotSkipAuthentication() throws Exception {
  for(String path:new String[]{"/api/admin;ignored/orders","/api;ignored/admin/orders"}){
   assertFalse(interceptor.preHandle(request(path,"192.0.2.70"),new MockHttpServletResponse(),new Object()));
  }
  MockHttpServletRequest options=new MockHttpServletRequest("OPTIONS","/api/admin/orders");
  options.setRemoteAddr("192.0.2.71");
  assertFalse(interceptor.preHandle(options,new MockHttpServletResponse(),new Object()));
  options.addHeader("Origin","http://localhost:5173");
  options.addHeader("Access-Control-Request-Method","GET");
  assertTrue(interceptor.preHandle(options,new MockHttpServletResponse(),new Object()));
 }

 @Test
 void rateLimitsRepeatedFailedAttempts() throws Exception {
  int status=0;
  for(int i=0;i<10;i++){
   MockHttpServletResponse response=new MockHttpServletResponse();
   assertFalse(interceptor.preHandle(request("/api/admin/orders","192.0.2.30"),response,new Object()));
   status=response.getStatus();
  }
  assertEquals(429,status);
  MockHttpServletResponse blocked=new MockHttpServletResponse();
  assertFalse(interceptor.preHandle(request("/api/admin/reviews","192.0.2.30"),blocked,new Object()));
  assertEquals(429,blocked.getStatus());
 }

 @Test
 void storesInitialCredentialAsPlaintextAndChecksTheStoredValue(){
  AdminCredentialRepository repository=mock(AdminCredentialRepository.class);
  when(repository.existsById(1L)).thenReturn(false);
  when(repository.save(any(AdminCredential.class))).thenAnswer(call->call.getArgument(0));
  AdminCredentialService service=new AdminCredentialService(repository,"plain-text-test-key");
  service.initializeCredential();
  var saved=org.mockito.ArgumentCaptor.forClass(AdminCredential.class);
  verify(repository).save(saved.capture());
  assertEquals("plain-text-test-key",saved.getValue().getAdminKey());

  when(repository.findById(eq(1L))).thenReturn(Optional.of(saved.getValue()));
  assertTrue(service.matches("plain-text-test-key"));
  assertFalse(service.matches("incorrect-key"));
  assertFalse(service.matches(null));
 }

 @Test
 void preservesExistingCredentialAndUsesManualDatabaseChanges(){
  AdminCredentialRepository repository=mock(AdminCredentialRepository.class);
  AdminCredential credential=new AdminCredential("existing-key");
  when(repository.findById(1L)).thenReturn(Optional.of(credential));
  when(repository.existsById(1L)).thenReturn(true);
  AdminCredentialService service=new AdminCredentialService(repository,"different-environment-key");
  service.initializeCredential();
  assertTrue(service.matches("existing-key"));
  assertFalse(service.matches("different-environment-key"));
  credential.setAdminKey("manually-changed-key");
  service.initializeCredential();
  assertTrue(service.matches("manually-changed-key"));
  assertFalse(service.matches("existing-key"));
  assertEquals("manually-changed-key",credential.getAdminKey());
  verify(repository,never()).save(any());
 }

 private MockHttpServletRequest request(String path,String remoteAddress){
  MockHttpServletRequest request=new MockHttpServletRequest("GET",path);
  request.setRemoteAddr(remoteAddress);
  return request;
 }
}
