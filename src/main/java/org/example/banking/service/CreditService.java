package org.example.banking.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreditService {

    @Transactional(propagation = Propagation.MANDATORY)
    public void Credit(){

    }
}
