package com.walz.store.admin;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminCredentialRepository extends JpaRepository<AdminCredential,Long> {
 @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
 @org.springframework.data.jpa.repository.Query("select c from AdminCredential c where c.id = :id")
 java.util.Optional<AdminCredential> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
