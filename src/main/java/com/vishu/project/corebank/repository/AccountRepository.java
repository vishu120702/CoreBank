package com.vishu.project.corebank.repository;

import com.vishu.project.corebank.model.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, String> {

    // Locks the account row until the surrounding transaction commits or rolls back
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.accountNumber = :id")
    Optional<Account> findByIdForUpdate(@Param("id") String id);
}