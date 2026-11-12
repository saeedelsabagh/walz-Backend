package com.walz.store.product;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api")
public class ProductController {
 private final ProductRepository repo;
 public ProductController(ProductRepository r){repo=r;}
 @GetMapping("/products") public List<Product> all(@RequestParam(required=false) String category){
  return category==null||category.isBlank()?repo.findByActiveTrueOrderByCreatedAtDesc():repo.findByCategoryIgnoreCaseAndActiveTrueOrderByCreatedAtDesc(category);
 }
 @GetMapping("/products/{id}") public Product one(@PathVariable Long id){return repo.findById(id).filter(Product::isActive).orElseThrow();}
 @PostMapping("/admin/products") public Product create(@Valid @RequestBody Product p){p.setId(null);return repo.save(p);}
 @org.springframework.transaction.annotation.Transactional
 @PutMapping("/admin/products/{id}") public Product update(@PathVariable Long id,@Valid @RequestBody Product input){
  Product p=repo.findByIdForUpdate(id).orElseThrow(); p.setName(input.getName());p.setCategory(input.getCategory());p.setDescription(input.getDescription());
  p.setPrice(input.getPrice());p.setImageUrl(input.getImageUrl());p.setImageUrls(input.getImageUrls());p.setSizes(input.getSizes());p.setColors(input.getColors());p.setStock(input.getStock());p.setActive(input.isActive());return repo.save(p);
 }
 @org.springframework.transaction.annotation.Transactional
 @DeleteMapping("/admin/products/{id}") public void delete(@PathVariable Long id){Product p=repo.findByIdForUpdate(id).orElseThrow();p.setActive(false);repo.save(p);}
}
