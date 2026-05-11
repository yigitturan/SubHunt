package com.yigit.subscriptionhunter.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionRecordResponseDto {

    private Long id;
    private LocalDate transactionDate;
    private String merchantName;
    private BigDecimal amount;
    private String description;

    public TransactionRecordResponseDto() {
    }

    public TransactionRecordResponseDto(Long id, LocalDate transactionDate, String merchantName, BigDecimal amount, String description) {
        this.id = id;
        this.transactionDate = transactionDate;
        this.merchantName = merchantName;
        this.amount = amount;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}