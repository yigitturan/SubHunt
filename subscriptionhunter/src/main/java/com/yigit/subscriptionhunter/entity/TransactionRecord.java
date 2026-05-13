package com.yigit.subscriptionhunter.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;


@Entity // database de tablo olustur
@Table(
        name = "transaction_records",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_transaction_record_natural_key",
                        columnNames = {
                                "transaction_date",
                                "merchant_name",
                                "amount",
                                "transaction_type"
                        }
                )
        }
)

public class TransactionRecord {


    @Id // bu alan primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // id yi biz elle veremeyiz otomatik uretir +1
    private Long id;

    @NotNull(message = "Islem tarihi bos olamaz")
    private LocalDate transactionDate;

    @NotBlank(message = "Merchant name bos olamaz")
    private String merchantName;

    private String rawMerchantName;

    private BigDecimal amount;

    private String description;

    private Long userId;

    private String currency = "TRY";

    @Enumerated(EnumType.STRING) // 0 1 gibi sayilar yerine db ye string yaziyoruz daha guvenli
    private TransactionType transactionType = TransactionType.DEBIT;

    private Long importId;



    public TransactionRecord() {
    }

    public TransactionRecord(LocalDate transactionDate, String merchantName, BigDecimal amount, String description) {
        this.transactionDate = transactionDate;
        this.merchantName = merchantName;
        this.rawMerchantName = merchantName;
        this.amount = amount;
        this.description = description;
    }


    public Long getId() {
        return id;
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

    public String getRawMerchantName() {
        return rawMerchantName;
    }

    public void setRawMerchantName(String rawMerchantName) {
        this.rawMerchantName = rawMerchantName;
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

