package com.yigit.subscriptionhunter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionRecordRequestDto {

    @NotNull(message = "Islem tarihi bos olamaz")
    private LocalDate transactionDate;

    @NotBlank(message = "Merchant name bos olamaz")
    private String merchantName;

    @NotNull(message = "Tutar bos olamaz")
    private BigDecimal amount;

    private String description;

    public TransactionRecordRequestDto() {
    }

    public TransactionRecordRequestDto(LocalDate transactionDate, String merchantName, BigDecimal amount, String description) {
        this.transactionDate = transactionDate;
        this.merchantName = merchantName;
        this.amount = amount;
        this.description = description;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}