package org.example.banking.repository;

import org.example.banking.entity.Transactionlogentity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Transactionlog extends JpaRepository<Transactionlogentity,Long> {

}
