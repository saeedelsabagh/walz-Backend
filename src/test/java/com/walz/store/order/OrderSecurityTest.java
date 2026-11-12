package com.walz.store.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.walz.store.order.dto.CreateOrderRequest;
import com.walz.store.product.Product;
import com.walz.store.product.ProductRepository;
import com.walz.store.push.OrderPushService;
import com.walz.store.common.ApiExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderSecurityTest {
 private ProductRepository products;
 private OrderRepository orders;
 private OrderService service;
 private Product product;
 private MockMvc mvc;
 private static final String REQUEST="""
  {"customerName":"Test","phone":"01012345678","governorate":"Cairo","city":"Cairo","address":"Test address",
   "total":1,"subtotal":1,"shipping":-500,"status":"DELIVERED","id":900,
   "items":[{"productId":1,"quantity":2,"size":"M","color":"Black","unitPrice":0.01,"price":0.01,"lineTotal":0.02}]}
  """;

 @BeforeEach void setup(){
  products=mock(ProductRepository.class);orders=mock(OrderRepository.class);
  service=new OrderService(products,orders);
  product=new Product();product.setId(1L);product.setName("Hoodie");product.setPrice(new BigDecimal("799.00"));product.setStock(5);
  when(products.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
  when(orders.save(any())).thenAnswer(invocation->invocation.getArgument(0));
  mvc=MockMvcBuilders.standaloneSetup(new OrderController(service,orders,mock(OrderPushService.class)))
   .setControllerAdvice(new ApiExceptionHandler()).build();
 }

 @Test void forgedPricesTotalsStatusAndIdCannotOverrideServerValues() throws Exception {
  mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
   .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1598))
   .andExpect(jsonPath("$.shipping").value(0)).andExpect(jsonPath("$.status").value("NEW"))
   .andExpect(jsonPath("$.items[0].unitPrice").value(799));
  assertEquals(3,product.getStock());
 }

 @Test void negativeZeroAndExcessiveQuantitiesAreRejected() throws Exception {
  for(int quantity:new int[]{-1,0,21})mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
   .content(REQUEST.replace("\"quantity\":2","\"quantity\":"+quantity))).andExpect(status().isBadRequest());
  verifyNoInteractions(products,orders);
 }

 @Test void unavailableOrInsufficientStockCannotBeOrdered() throws Exception {
  product.setActive(false);
  mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(REQUEST)).andExpect(status().isBadRequest());
  product.setActive(true);product.setStock(1);
  mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(REQUEST)).andExpect(status().isConflict());
  verify(orders,never()).save(any());
 }

 @Test void duplicateLinesCannotBypassStockCheck() throws Exception {
  var request=new ObjectMapper().configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,false).readValue(REQUEST,CreateOrderRequest.class);
  product.setStock(3);
  var duplicated=new CreateOrderRequest(request.customerName(),request.phone(),request.governorate(),request.city(),request.address(),null,
   java.util.List.of(request.items().get(0),request.items().get(0)));
  assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.create(duplicated));
  verify(orders,never()).save(any());
 }

 @Test void cancellationRestoresStockOnceAndCannotBeReopened(){
  CustomerOrder order=new CustomerOrder();
  OrderItem item=new OrderItem();item.setProductId(1L);item.setQuantity(2);order.getItems().add(item);
  when(orders.findByIdForUpdate(1L)).thenReturn(Optional.of(order));
  service.updateStatus(1L,OrderStatus.CANCELLED);service.updateStatus(1L,OrderStatus.CANCELLED);
  assertEquals(7,product.getStock());
  assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.updateStatus(1L,OrderStatus.NEW));
  service.delete(1L);assertEquals(7,product.getStock());
 }
}
