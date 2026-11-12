package com.walz.store.review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ReviewRepository extends JpaRepository<Review,Long> {
 List<Review> findByPublishedTrueOrderByCreatedAtDesc();
 List<Review> findAllByOrderByCreatedAtDesc();
}
