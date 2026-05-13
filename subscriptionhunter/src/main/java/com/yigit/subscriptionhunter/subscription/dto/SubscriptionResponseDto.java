package com.yigit.subscriptionhunter.subscription.dto;

import com.yigit.subscriptionhunter.subscription.entity.BillingCycle;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class SubscriptionResponseDto {

    private Long id;
    private String merchantName;
    private BigDecimal averageAmount;
    private String currency;
    private BillingCycle billingCycle;
    private LocalDate firstSeenDate;
    private LocalDate lastSeenDate;
    private int occurrenceCount;
    private int matchedTransactionCount;
    private List<Long> matchedTransactionIds;
    private List<Long> intervalDays;
    private BigDecimal amountVariancePercent;
    private double confidenceScore;
    private String detectionReason;
    private boolean active;

    public SubscriptionResponseDto() {
    }

    public SubscriptionResponseDto(
            Long id,
            String merchantName,
            BigDecimal averageAmount,
            String currency,
            BillingCycle billingCycle,
            LocalDate firstSeenDate,
            LocalDate lastSeenDate,
            int occurrenceCount,
            int matchedTransactionCount,
            List<Long> matchedTransactionIds,
            List<Long> intervalDays,
            BigDecimal amountVariancePercent,
            double confidenceScore,
            String detectionReason,
            boolean active
    ) {
        this.id = id;
        this.merchantName = merchantName;
        this.averageAmount = averageAmount;
        this.currency = currency;
        this.billingCycle = billingCycle;
        this.firstSeenDate = firstSeenDate;
        this.lastSeenDate = lastSeenDate;
        this.occurrenceCount = occurrenceCount;
        this.matchedTransactionCount = matchedTransactionCount;
        this.matchedTransactionIds = matchedTransactionIds;
        this.intervalDays = intervalDays;
        this.amountVariancePercent = amountVariancePercent;
        this.confidenceScore = confidenceScore;
        this.detectionReason = detectionReason;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public BigDecimal getAverageAmount() {
        return averageAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public LocalDate getFirstSeenDate() {
        return firstSeenDate;
    }

    public LocalDate getLastSeenDate() {
        return lastSeenDate;
    }

    public int getOccurrenceCount() {
        return occurrenceCount;
    }

    public int getMatchedTransactionCount() {
        return matchedTransactionCount;
    }

    public List<Long> getMatchedTransactionIds() {
        return matchedTransactionIds;
    }

    public List<Long> getIntervalDays() {
        return intervalDays;
    }

    public BigDecimal getAmountVariancePercent() {
        return amountVariancePercent;
    }

    public double getConfidenceScore() {
        return confidenceScore;
    }

    public String getDetectionReason() {
        return detectionReason;
    }

    public boolean isActive() {
        return active;
    }
}
