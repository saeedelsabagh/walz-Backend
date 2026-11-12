package com.walz.store.product;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class SeedData {
    @Bean
    CommandLineRunner seedProducts(ProductRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            add(repo, "Walz Essential Hoodie — Olive", "Hoodies", "Oversized heavyweight hoodie for everyday wear.", 799, "https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&w=900&q=80", "S,M,L,XL,XXL", "Olive,Black", 20);
            add(repo, "Walz Essential Hoodie — Black", "Hoodies", "Clean everyday fit with a minimal Walz mark.", 799, "https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&w=900&q=80", "S,M,L,XL,XXL", "Black", 18);
            add(repo, "Classic Relaxed Jeans — Blue", "Jeans", "Relaxed fit denim with a timeless wash.", 999, "https://images.unsplash.com/photo-1542272604-787c3835535d?auto=format&fit=crop&w=900&q=80", "30,32,34,36", "Blue", 15);
            add(repo, "Straight Fit Jeans — Black", "Jeans", "Versatile black denim for daily outfits.", 1099, "https://images.unsplash.com/photo-1541099649105-f69ad21f3246?auto=format&fit=crop&w=900&q=80", "30,32,34,36", "Black", 12);
        };
    }

    private void add(ProductRepository r, String n, String c, String d, int price, String image, String sizes, String colors, int stock) {
        Product p = new Product();
        p.setName(n);
        p.setCategory(c);
        p.setDescription(d);
        p.setPrice(BigDecimal.valueOf(price));
        p.setImageUrl(image);
        p.setSizes(sizes);
        p.setColors(colors);
        p.setStock(stock);
        r.save(p);
    }
}
