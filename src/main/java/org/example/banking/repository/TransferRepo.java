package org.example.banking.repository;

import org.example.banking.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransferRepo extends JpaRepository<Transfer, Long> {

    Optional<Transfer> findByFromAccountAndIdempotencyKey(String fromAccount, String idempotencyKey);
}
