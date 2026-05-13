package com.yigit.subscriptionhunter.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.yigit.subscriptionhunter.entity.TransactionType;


public class TransactionRecordResponseDto {

    private Long id;
    private LocalDate transactionDate;
    private String merchantName;
    private String rawMerchantName;
    private BigDecimal amount;
    private String description;

    private Long userId;
    private String currency;
    private TransactionType transactionType;
    private Long importId;


    public TransactionRecordResponseDto() {
    }

    public TransactionRecordResponseDto(
            Long id,
            LocalDate transactionDate,
            String merchantName,
            String rawMerchantName,
            BigDecimal amount,
            String description,
            Long userId,
            String currency,
            TransactionType transactionType,
            Long importId
    ) {
        this.id = id;
        this.transactionDate = transactionDate;
        this.merchantName = merchantName;
        this.rawMerchantName = rawMerchantName;
        this.amount = amount;
        this.description = description;
        this.userId = userId;
        this.currency = currency;
        this.transactionType = transactionType;
        this.importId = importId;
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

    public String getRawMerchantName() {
        return rawMerchantName;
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

    public void setRawMerchantName(String rawMerchantName) {
        this.rawMerchantName = rawMerchantName;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public Long getImportId() {
        return importId;
    }

    public void setImportId(Long importId) {
        this.importId = importId;
    }

}
