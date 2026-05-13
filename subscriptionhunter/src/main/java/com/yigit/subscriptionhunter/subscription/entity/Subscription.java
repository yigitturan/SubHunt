package com.yigit.subscriptionhunter.subscription.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Normalize edilmis merchant adi uzerinden abonelik takip edilir.
    private String merchantName;

    private BigDecimal averageAmount;

    private String currency = "TRY";

    @Enumerated(EnumType.STRING)
    private BillingCycle billingCycle = BillingCycle.UNKNOWN;

    private LocalDate firstSeenDate;

    private LocalDate lastSeenDate;

    private int occurrenceCount;

    // 0.0 - 1.0 arasi guven skoru.
    private double confidenceScore;

    @Transient
    private List<Long> intervalDays = new ArrayList<>();

    @Transient
    private BigDecimal amountVariancePercent = BigDecimal.ZERO;

    @Transient
    private List<Long> matchedTransactionIds = new ArrayList<>();

    private boolean active = true;

    public Subscription() {
    }

    public Subscription(
            String merchantName,
            BigDecimal averageAmount,
            String currency,
            BillingCycle billingCycle,
            LocalDate firstSeenDate,
            LocalDate lastSeenDate,
            int occurrenceCount,
            double confidenceScore,
            boolean active
    ) {
        this.merchantName = merchantName;
        this.averageAmount = averageAmount;
        this.currency = currency;
        this.billingCycle = billingCycle;
        this.firstSeenDate = firstSeenDate;
        this.lastSeenDate = lastSeenDate;
        this.occurrenceCount = occurrenceCount;
        this.confidenceScore = confidenceScore;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    public BigDecimal getAverageAmount() {
        return averageAmount;
    }

    public void setAverageAmount(BigDecimal averageAmount) {
        this.averageAmount = averageAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public void setBillingCycle(BillingCycle billingCycle) {
        this.billingCycle = billingCycle;
    }

    public LocalDate getFirstSeenDate() {
        return firstSeenDate;
    }

    public void setFirstSeenDate(LocalDate firstSeenDate) {
        this.firstSeenDate = firstSeenDate;
    }

    public LocalDate getLastSeenDate() {
        return lastSeenDate;
    }

    public void setLastSeenDate(LocalDate lastSeenDate) {
        this.lastSeenDate = lastSeenDate;
    }

    public int getOccurrenceCount() {
        return occurrenceCount;
    }

    public void setOccurrenceCount(int occurrenceCount) {
        this.occurrenceCount = occurrenceCount;
    }

    public double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public List<Long> getIntervalDays() {
        return intervalDays;
    }

    public void setIntervalDays(List<Long> intervalDays) {
        this.intervalDays = intervalDays;
    }

    public BigDecimal getAmountVariancePercent() {
        return amountVariancePercent;
    }

    public void setAmountVariancePercent(BigDecimal amountVariancePercent) {
        this.amountVariancePercent = amountVariancePercent;
    }

    public List<Long> getMatchedTransactionIds() {
        return matchedTransactionIds;
    }

    public void setMatchedTransactionIds(List<Long> matchedTransactionIds) {
        this.matchedTransactionIds = matchedTransactionIds;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
