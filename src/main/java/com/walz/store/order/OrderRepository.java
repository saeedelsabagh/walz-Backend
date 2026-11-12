package com.walz.store.order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface OrderRepository extends JpaRepository<CustomerOrder,Long> {
 @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
 @Query("select o from CustomerOrder o where o.id = :id")
 java.util.Optional<CustomerOrder> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
 @Query("select distinct o from CustomerOrder o left join fetch o.items order by o.createdAt desc")
 List<CustomerOrder> findAllWithItemsOrderByCreatedAtDesc();
}
