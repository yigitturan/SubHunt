package com.yigit.subscriptionhunter.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;


@Entity // database de tablo olustur
@Table(name = "transaction_records") //tablo ismi bu olsun
public class TransactionRecord {


    @Id // bu alan primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // id yi biz elle veremeyiz otomatik uretir +1
    private Long id;

    @NotNull(message = "Islem tarihi bos olamaz")
    private LocalDate transactionDate;

    @NotBlank(message = "Merchant name bos olamaz")
    private String merchantName;

    private BigDecimal amount;

    private String description;

    public TransactionRecord() {
    }

    public TransactionRecord(LocalDate transactionDate, String merchantName, BigDecimal amount, String description) {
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

