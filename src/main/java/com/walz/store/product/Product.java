package com.walz.store.product;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Entity @Table(name="products")
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank private String name;
 @NotBlank private String category;
 @Column(length=2000) private String description;
 @NotNull @DecimalMin("0.01") private BigDecimal price;
 @NotBlank @Column(length=1000) private String imageUrl;
 @ElementCollection
 @CollectionTable(name="product_images",joinColumns=@JoinColumn(name="product_id"))
 @OrderColumn(name="image_order")
 @Column(name="image_url",nullable=false,length=1000)
 private List<String> imageUrls=new ArrayList<>();
 private String sizes;
 private String colors;
 @Min(0) private int stock;
 private boolean active=true;
 private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getCategory(){return category;} public void setCategory(String v){category=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal v){price=v;}
 public String getImageUrl(){return imageUrl;} public void setImageUrl(String v){imageUrl=v;}
 public List<String> getImageUrls(){return imageUrls;} public void setImageUrls(List<String> v){imageUrls=v==null?new ArrayList<>():new ArrayList<>(v);}
 public String getSizes(){return sizes;} public void setSizes(String v){sizes=v;}
 public String getColors(){return colors;} public void setColors(String v){colors=v;}
 public int getStock(){return stock;} public void setStock(int v){stock=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
