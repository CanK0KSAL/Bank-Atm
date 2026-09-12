package com.canbey.bankatm.model;

import com.canbey.bankatm.model.enums.TransactionType;
import com.canbey.bankatm.util.MoneyUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {

    private final String transactionId;
    private final String accountNumber;
    private final String relatedAccountNumber;
    private final TransactionType type;
    private final BigDecimal amount;
    private final BigDecimal balanceAfterTransaction;
    private final String description;
    private final LocalDateTime timestamp;

    public Transaction(String transactionId,
                       String accountNumber,
                       String relatedAccountNumber,
                       TransactionType type,
                       BigDecimal amount,
                       BigDecimal balanceAfterTransaction,
                       String description,
                       LocalDateTime timestamp) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.relatedAccountNumber = relatedAccountNumber;
        this.type = type;
        this.amount = MoneyUtil.normalize(amount);
        this.balanceAfterTransaction = MoneyUtil.normalize(balanceAfterTransaction);
        this.description = description;
        this.timestamp = timestamp;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getRelatedAccountNumber() {
        return relatedAccountNumber;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfterTransaction() {
        return balanceAfterTransaction;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}