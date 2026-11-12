package com.walz.store.order;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class CustomerDirectoryService {
 private final OrderRepository orders;
 public CustomerDirectoryService(OrderRepository orders){this.orders=orders;}

 public List<CustomerSummary> search(String search){
  String term=search==null?"":search.trim().toLowerCase(Locale.ROOT);
  String phoneTerm=canonicalPhone(term);
  Map<String,CustomerSummary> grouped=new LinkedHashMap<>();
  for(CustomerOrder order:orders.findAllWithItemsOrderByCreatedAtDesc()){
   String phoneKey=canonicalPhone(order.getPhone());
   String key=phoneKey.isBlank()?"name:"+Objects.toString(order.getCustomerName(),"unknown").trim().toLowerCase(Locale.ROOT):phoneKey;
   CustomerSummary customer=grouped.computeIfAbsent(key,ignored->new CustomerSummary(key,order.getCustomerName(),order.getPhone(),order.getCity(),order.getGovernorate(),0,0,order.getCreatedAt(),order.getId()));
   customer.orderCount++;
   customer.pieceCount+=order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
   if(order.getCreatedAt()!=null&&(customer.lastOrderAt==null||order.getCreatedAt().isAfter(customer.lastOrderAt))){
    customer.lastOrderAt=order.getCreatedAt();customer.lastOrderId=order.getId();customer.name=order.getCustomerName();customer.phone=order.getPhone();customer.city=order.getCity();customer.governorate=order.getGovernorate();
   }
  }
  return grouped.values().stream()
   .filter(customer->term.isBlank()||Objects.toString(customer.name,"").toLowerCase(Locale.ROOT).contains(term)||(!phoneTerm.isBlank()&&digits(canonicalPhone(customer.phone)).contains(phoneTerm)))
   .sorted(Comparator.comparingInt((CustomerSummary c)->c.orderCount).reversed().thenComparing(c->c.lastOrderAt,Comparator.nullsLast(Comparator.reverseOrder())))
   .toList();
 }

 private static String canonicalPhone(String value){
  String phone=digits(value);
  if(phone.startsWith("0020"))phone=phone.substring(2);
  if(phone.startsWith("0"))phone="20"+phone.substring(1);
  return phone;
 }
 private static String digits(String value){
  StringBuilder result=new StringBuilder();
  for(char c:Objects.toString(value,"").toCharArray()){
   if(c>='0'&&c<='9')result.append(c);
   else if(c>='٠'&&c<='٩')result.append((char)('0'+c-'٠'));
   else if(c>='۰'&&c<='۹')result.append((char)('0'+c-'۰'));
  }
  return result.toString();
 }

 public static final class CustomerSummary {
  private final String key;
  private String name;
  private String phone;
  private String city;
  private String governorate;
  private int orderCount;
  private int pieceCount;
  private LocalDateTime lastOrderAt;
  private Long lastOrderId;
  private CustomerSummary(String key,String name,String phone,String city,String governorate,int orderCount,int pieceCount,LocalDateTime lastOrderAt,Long lastOrderId){this.key=key;this.name=name;this.phone=phone;this.city=city;this.governorate=governorate;this.orderCount=orderCount;this.pieceCount=pieceCount;this.lastOrderAt=lastOrderAt;this.lastOrderId=lastOrderId;}
  public String getKey(){return key;} public String getName(){return name;} public String getPhone(){return phone;} public String getCity(){return city;} public String getGovernorate(){return governorate;} public int getOrderCount(){return orderCount;} public int getPieceCount(){return pieceCount;} public LocalDateTime getLastOrderAt(){return lastOrderAt;} public Long getLastOrderId(){return lastOrderId;}
 }
}
