package com.walz.store.order;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
@Entity @Table(name="customer_orders")
public class CustomerOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String customerName; private String phone; private String governorate; private String city;
 @Column(length=1000) private String address; @Column(length=1000) private String notes;
 private BigDecimal subtotal; private BigDecimal shipping=BigDecimal.ZERO; private BigDecimal total;
 private String paymentMethod="CASH_ON_DELIVERY";
 @Enumerated(EnumType.STRING) private OrderStatus status=OrderStatus.NEW;
 private LocalDateTime createdAt=LocalDateTime.now();
 @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.EAGER) private List<OrderItem> items=new ArrayList<>();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getCustomerName(){return customerName;} public void setCustomerName(String v){customerName=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getGovernorate(){return governorate;} public void setGovernorate(String v){governorate=v;}
 public String getCity(){return city;} public void setCity(String v){city=v;}
 public String getAddress(){return address;} public void setAddress(String v){address=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
 public BigDecimal getSubtotal(){return subtotal;} public void setSubtotal(BigDecimal v){subtotal=v;}
 public BigDecimal getShipping(){return shipping;} public void setShipping(BigDecimal v){shipping=v;}
 public BigDecimal getTotal(){return total;} public void setTotal(BigDecimal v){total=v;}
 public String getPaymentMethod(){return paymentMethod;} public void setPaymentMethod(String v){paymentMethod=v;}
 public OrderStatus getStatus(){return status;} public void setStatus(OrderStatus v){status=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
 public List<OrderItem> getItems(){return items;} public void setItems(List<OrderItem> v){items=v;}
}
