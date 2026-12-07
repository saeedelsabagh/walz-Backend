package com.walz.store.order;

import com.walz.store.order.dto.CreateOrderRequest;
import com.walz.store.product.Product;
import com.walz.store.product.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={
 "spring.config.import=", "spring.datasource.url=jdbc:h2:mem:security;MODE=MySQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000",
 "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password=",
 "spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false", "walz.admin.key=integration-test-only-key",
 "walz.push.public-key=", "walz.push.private-key="
})
@AutoConfigureMockMvc
class BackendSecurityIntegrationTest {
 @Autowired MockMvc mvc;
 @Autowired ProductRepository products;
 @Autowired OrderRepository orders;
 @Autowired OrderService service;
 @Autowired com.walz.store.admin.AdminCredentialRepository credentials;
 @Autowired com.walz.store.admin.AdminCredentialService credentialService;

 @Test void pushConfigurationAndTestEndpointRemainProtected() throws Exception {
  mvc.perform(get("/api/admin/push-subscriptions/config")).andExpect(status().isUnauthorized());
  mvc.perform(post("/api/admin/push-subscriptions/test")).andExpect(status().isUnauthorized());
  mvc.perform(get("/api/admin/push-subscriptions/config").header("X-Admin-Key","integration-test-only-key"))
   .andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store"))
   .andExpect(jsonPath("$.configured").value(false)).andExpect(jsonPath("$.publicKey").value(""));
  mvc.perform(post("/api/admin/push-subscriptions/test").header("X-Admin-Key","integration-test-only-key")).andExpect(status().isServiceUnavailable());
 }

 @Test void anonymousUsersCannotReadOrChangeAdminData() throws Exception {
  String[] paths={"/api/admin/products","/api/admin/products/1","/api/admin/products/images",
   "/api/admin/orders","/api/admin/orders/1","/api/admin/orders/1/status",
   "/api/admin/customers","/api/admin/reviews","/api/admin/reviews/1/visibility",
   "/api/admin/complaints","/api/admin/analytics/visitors","/api/admin/push-subscriptions","/api/admin/credentials/key"};
  for(String path:paths)for(String method:List.of("GET","POST","PUT","DELETE")){
   // Vary addresses so the test checks authorization rather than the brute-force block.
   var request=request(org.springframework.http.HttpMethod.valueOf(method),path)
    .contentType(path.endsWith("/images")?"multipart/form-data":"application/json")
    .with(r->{r.setRemoteAddr("192.0.2."+System.nanoTime());return r;});
   int result=mvc.perform(request).andReturn().getResponse().getStatus();
   assertTrue(result==401||result==405,"Unexpected status "+result+" for "+method+" "+path);
  }
 }

 @Test void alteredAdminPathsMustStillRequireAuthentication() throws Exception {
  for(String path:List.of("/api/admin;ignored/orders","/api;ignored/admin/orders"))
   mvc.perform(get(path)).andExpect(status().isUnauthorized());
 }

 @Test void alteredAdminPathMustNotAllowChangingPrices() throws Exception {
  Product p=product(5);
  String body="{\"name\":\"Security test\",\"category\":\"Hoodies\",\"imageUrl\":\"/test.png\",\"price\":1,\"stock\":5,\"active\":true}";
  mvc.perform(put("/api/admin;ignored/products/"+p.getId()).contentType("application/json").content(body))
   .andExpect(status().isUnauthorized());
  assertEquals(0,new BigDecimal("799.00").compareTo(products.findById(p.getId()).orElseThrow().getPrice()));
 }

 @Test void authorizedAdminCanReadAndAnonymousUsersCanReadProducts() throws Exception {
  mvc.perform(get("/api/admin/orders").header("X-Admin-Key","integration-test-only-key")).andExpect(status().isOk());
  mvc.perform(get("/api/products")).andExpect(status().isOk());
 }

 @Test void keyChangeRejectsMissingAndWrongCurrentKeys() throws Exception {
  String body="{\"newKey\":\"replacement-test-key-123\",\"confirmKey\":\"replacement-test-key-123\"}";
  mvc.perform(post("/api/admin/credentials/key").contentType("application/json").content(body)).andExpect(status().isUnauthorized());
  mvc.perform(post("/api/admin/credentials/key").header("X-Admin-Key","wrong-key").contentType("application/json").content(body)).andExpect(status().isUnauthorized());
  assertTrue(credentialService.matches("integration-test-only-key"));
 }

 @Test void keyChangeValidatesLengthConfirmationAndDifferentKey() throws Exception {
  for(String body:List.of(
   "{\"newKey\":\"short\",\"confirmKey\":\"short\"}",
   "{\"newKey\":\"replacement-test-key-123\",\"confirmKey\":\"different-test-key-123\"}",
   "{\"newKey\":\"integration-test-only-key\",\"confirmKey\":\"integration-test-only-key\"}",
   "{\"newKey\":\"key containing spaces\",\"confirmKey\":\"key containing spaces\"}"))
   mvc.perform(post("/api/admin/credentials/key").header("X-Admin-Key","integration-test-only-key").contentType("application/json").content(body)).andExpect(status().isBadRequest());
  assertTrue(credentialService.matches("integration-test-only-key"));
 }

 @Test void keyChangeStoresPlaintextRevokesOldKeyAndProtectsAlteredRoute() throws Exception {
  String body="{\"newKey\":\"replacement-test-key-123\",\"confirmKey\":\"replacement-test-key-123\"}";
  try{
   mvc.perform(post("/api/admin;ignored/credentials/key").contentType("application/json").content(body)).andExpect(status().isUnauthorized());
   mvc.perform(post("/api/admin/credentials/key").header("X-Admin-Key","integration-test-only-key").contentType("application/json").content(body))
    .andExpect(status().isNoContent()).andExpect(header().string("Cache-Control","no-store")).andExpect(content().string(""));
   assertEquals("replacement-test-key-123",credentials.findById(1L).orElseThrow().getAdminKey());
   mvc.perform(get("/api/admin/orders").header("X-Admin-Key","integration-test-only-key")).andExpect(status().isUnauthorized());
   mvc.perform(get("/api/admin/orders").header("X-Admin-Key","replacement-test-key-123")).andExpect(status().isOk());
   mvc.perform(post("/api/admin/credentials/key").header("X-Admin-Key","integration-test-only-key").contentType("application/json").content(body)).andExpect(status().isUnauthorized());
  }finally{restoreTestCredential();}
 }

 @Test void concurrentChangesCannotReuseAnAlreadyRotatedKey() throws Exception {
  try{
   List<Boolean> results=concurrent(()->rotate("first-replacement-key-123"),()->rotate("second-replacement-key-123"));
   assertEquals(1,results.stream().filter(Boolean::booleanValue).count());
   assertFalse(credentialService.matches("integration-test-only-key"));
  }finally{restoreTestCredential();}
 }

 private boolean rotate(String newKey){
  try{credentialService.changeKey("integration-test-only-key",new com.walz.store.admin.ChangeAdminKeyRequest(newKey,newKey));return true;}
  catch(ResponseStatusException ex){assertEquals(401,ex.getStatusCode().value());return false;}
 }
 private void restoreTestCredential(){
  var credential=credentials.findById(1L).orElseThrow();credential.setAdminKey("integration-test-only-key");credentials.save(credential);
 }

 @Test void simultaneousOrdersCannotOversell() throws Exception {
  Product p=product(1);
  var request=order(p,1);
  List<Boolean> result=concurrent(()->{try{service.create(request);return true;}catch(ResponseStatusException ex){assertEquals(409,ex.getStatusCode().value());return false;}},
   ()->{try{service.create(request);return true;}catch(ResponseStatusException ex){assertEquals(409,ex.getStatusCode().value());return false;}});
  assertEquals(1,result.stream().filter(Boolean::booleanValue).count());
  assertEquals(0,products.findById(p.getId()).orElseThrow().getStock());
 }

 @Test void simultaneousCancellationsRestoreOnlyOnce() throws Exception {
  Product p=product(5);
  CustomerOrder order=service.create(order(p,2));
  concurrent(()->{service.updateStatus(order.getId(),OrderStatus.CANCELLED);return true;},
   ()->{service.updateStatus(order.getId(),OrderStatus.CANCELLED);return true;});
  assertEquals(5,products.findById(p.getId()).orElseThrow().getStock());
 }

 @Test void failedDuplicateLinesRollbackStock(){
  Product p=product(3);var initial=order(p,2);
  var duplicate=new CreateOrderRequest("Test","01012345678","Cairo","Cairo","Test address",null,
   List.of(initial.items().get(0),initial.items().get(0)));
  assertThrows(ResponseStatusException.class,()->service.create(duplicate));
  assertEquals(3,products.findById(p.getId()).orElseThrow().getStock());
 }

 private Product product(int stock){
  Product p=new Product();p.setName("Security test");p.setCategory("Hoodies");p.setImageUrl("/test.png");
  p.setPrice(new BigDecimal("799.00"));p.setStock(stock);p.setSizes("M");p.setColors("Black");return products.save(p);
 }
 private CreateOrderRequest order(Product p,int quantity){
  return new CreateOrderRequest("Test","01012345678","Cairo","Cairo","Test address",null,
   List.of(new CreateOrderRequest.Item(p.getId(),quantity,"M","Black")));
 }
 private <T> List<T> concurrent(Callable<T> first,Callable<T> second) throws Exception {
  ExecutorService executor=Executors.newFixedThreadPool(2);CountDownLatch ready=new CountDownLatch(2),start=new CountDownLatch(1);
  try{
   Callable<T> a=()->{ready.countDown();assertTrue(start.await(5,TimeUnit.SECONDS));return first.call();};
   Callable<T> b=()->{ready.countDown();assertTrue(start.await(5,TimeUnit.SECONDS));return second.call();};
   Future<T> fa=executor.submit(a),fb=executor.submit(b);
   assertTrue(ready.await(5,TimeUnit.SECONDS));start.countDown();
   return List.of(fa.get(20,TimeUnit.SECONDS),fb.get(20,TimeUnit.SECONDS));
  }finally{executor.shutdownNow();}
 }
}
