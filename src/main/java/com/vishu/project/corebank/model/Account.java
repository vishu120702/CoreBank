package com.vishu.project.corebank.model;

import com.vishu.project.corebank.util.Money;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "account_type")
public abstract class Account {

    @Id
    private String accountNumber;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Version
    private Long version;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer owner;

    // Hibernate-only constructor: do not use directly, use the one below
    protected Account() {}

    public Account(String accountNumber, BigDecimal balance, Customer owner) {
        this.accountNumber = accountNumber;
        this.balance = Money.of(balance);
        this.owner = owner;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = Money.of(balance);
    }

    public Customer getOwner() {
        return owner;
    }

    public void setOwner(Customer owner) {
        this.owner = owner;
    }

    public abstract BigDecimal getInterestRate(BigDecimal balance);

    public abstract BigDecimal getMinimumBalance();

    public abstract AccountType getAccountType();

    public BigDecimal calculateInterest() {
        return balance.multiply(getInterestRate(balance))
                .divide(BigDecimal.valueOf(100), Money.SCALE, Money.ROUNDING);
    }

    @Override
    public String toString() {
        return "Account [accountNumber=" + accountNumber + ", balance=" + balance + ", owner=" + owner + "]";
    }
}