package org.example.banking.repository;

import jakarta.persistence.LockModeType;
import org.example.banking.entity.Account;
import org.example.banking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AccountRepo extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNo(String accountNo);

    boolean existsByUser(User user);

    boolean existsByAccountNoAndUser_Email(String accountNo, String email);

    /** SELECT ... FOR UPDATE: other transfers touching this row wait until we commit. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.accountNo = :accountNo")
    Optional<Account> findAccountWithLockingByAccountNo(@Param("accountNo") String accountNo);
}
