package com.walz.store.order;
import com.walz.store.order.dto.CreateOrderRequest;
import com.walz.store.order.dto.UpdateOrderRequest;
import com.walz.store.product.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
@Service
public class OrderService {
 private final ProductRepository products; private final OrderRepository orders;
 public OrderService(ProductRepository p,OrderRepository o){products=p;orders=o;}
 @Transactional public CustomerOrder create(CreateOrderRequest req){
  CustomerOrder order=new CustomerOrder();order.setCustomerName(req.customerName());order.setPhone(req.phone());
  order.setGovernorate(req.governorate());order.setCity(req.city());order.setAddress(req.address());order.setNotes(req.notes());
  BigDecimal subtotal=BigDecimal.ZERO;
  java.util.Map<Long,Product> locked=new java.util.HashMap<>();
  req.items().stream().map(CreateOrderRequest.Item::productId).distinct().sorted().forEach(id->
   locked.put(id,products.findByIdForUpdate(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"))));
  for(var item:req.items()){
   Product p=locked.get(item.productId());
   if(!p.isActive())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Product is unavailable");
   if(p.getStock()<item.quantity())throw new ResponseStatusException(HttpStatus.CONFLICT,"Insufficient stock for "+p.getName());
   p.setStock(p.getStock()-item.quantity());
   OrderItem line=new OrderItem();line.setProductId(p.getId());line.setProductName(p.getName());line.setQuantity(item.quantity());
   line.setSize(item.size());line.setColor(item.color());line.setUnitPrice(p.getPrice());
   line.setLineTotal(p.getPrice().multiply(BigDecimal.valueOf(item.quantity())));line.setOrder(order);
   order.getItems().add(line);subtotal=subtotal.add(line.getLineTotal());
  }
  order.setSubtotal(subtotal);order.setShipping(BigDecimal.ZERO);order.setTotal(subtotal);return orders.save(order);
 }
 @Transactional public CustomerOrder updateStatus(Long id,OrderStatus newStatus){
  CustomerOrder order=orders.findByIdForUpdate(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
  if(order.getStatus()==OrderStatus.CANCELLED&&newStatus!=OrderStatus.CANCELLED)
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Cancelled orders cannot be reopened automatically");
  if(newStatus==OrderStatus.CANCELLED&&order.getStatus()!=OrderStatus.CANCELLED){
   restoreStock(order);
  }
  order.setStatus(newStatus);return orders.save(order);
 }
 @Transactional public CustomerOrder updateDetails(Long id,UpdateOrderRequest input){
  CustomerOrder order=orders.findByIdForUpdate(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
  order.setCustomerName(input.customerName());order.setPhone(input.phone());order.setGovernorate(input.governorate());
  order.setCity(input.city());order.setAddress(input.address());order.setNotes(input.notes());
  return orders.save(order);
 }
 @Transactional public void delete(Long id){
  CustomerOrder order=orders.findByIdForUpdate(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
  if(order.getStatus()==OrderStatus.NEW||order.getStatus()==OrderStatus.CONFIRMED||order.getStatus()==OrderStatus.PREPARING){
   restoreStock(order);
  }
  orders.delete(order);
 }
 private void restoreStock(CustomerOrder order){
  order.getItems().stream().sorted(java.util.Comparator.comparing(OrderItem::getProductId)).forEach(item->
   products.findByIdForUpdate(item.getProductId()).ifPresent(p->p.setStock(p.getStock()+item.getQuantity())));
 }
}
