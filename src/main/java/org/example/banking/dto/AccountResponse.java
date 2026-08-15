package org.example.banking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AccountResponse {

    private String accountNo;
    private String holderName;
    private BigDecimal balance;
    private String mobileNo;
    private LocalDate dob;

    public AccountResponse() {
    }

    public AccountResponse(String accountNo,
                           String holderName,
                           BigDecimal balance,
                           String mobileNo,
                           LocalDate dob) {
        this.accountNo = accountNo;
        this.holderName = holderName;
        this.balance = balance;
        this.mobileNo = mobileNo;
        this.dob = dob;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }
}