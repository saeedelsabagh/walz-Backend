package com.walz.store.push;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface AdminPushSubscriptionRepository extends JpaRepository<AdminPushSubscription,Long> {
 Optional<AdminPushSubscription> findByEndpoint(String endpoint);
 void deleteByEndpoint(String endpoint);
}
