package com.walz.store.order;
import com.walz.store.order.dto.CreateOrderRequest;
import com.walz.store.order.dto.UpdateOrderRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.walz.store.push.OrderPushService;
@RestController @RequestMapping("/api")
public class OrderController {
 private final OrderService service; private final OrderRepository repo; private final OrderPushService orderPush;
 public OrderController(OrderService s,OrderRepository r,OrderPushService p){service=s;repo=r;orderPush=p;}
 @PostMapping("/orders") public CustomerOrder create(@Valid @RequestBody CreateOrderRequest req){CustomerOrder order=service.create(req);orderPush.notifyNewOrder(order);return order;}
 @GetMapping("/admin/orders") public List<CustomerOrder> all(){return repo.findAllWithItemsOrderByCreatedAtDesc();}
 @PutMapping("/admin/orders/{id}/status") public CustomerOrder status(@PathVariable Long id,@RequestParam OrderStatus value){return service.updateStatus(id,value);}
 @PutMapping("/admin/orders/{id}") public CustomerOrder update(@PathVariable Long id,@Valid @RequestBody UpdateOrderRequest request){return service.updateDetails(id,request);}
 @DeleteMapping("/admin/orders/{id}") public void delete(@PathVariable Long id){service.delete(id);}
}
