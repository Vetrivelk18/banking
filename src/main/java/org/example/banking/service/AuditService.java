package org.example.banking.service;

import org.example.banking.entity.Transactionlogentity;
import org.example.banking.repository.Transactionlog;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AuditService {

  private final Transactionlog repo;

    public AuditService(Transactionlog repo) {
        this.repo = repo;
    }


    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void audit(String from, String to, BigDecimal amount,String staus,String message){

        Transactionlogentity log1 = new Transactionlogentity();
        log1.setFromAcoount(from);
        log1.setToAccount(to);
        log1.setAmount(amount);
        log1.setStatus(staus);
        log1.setMessage(message);
        //System.out.println(msg);
        repo.save(log1);
    }
}
