package com.yigit.subscriptionhunter.subscription.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@ConfigurationProperties(prefix = "subscription.detection")
public class SubscriptionDetectionProperties {

    private BigDecimal amountTolerancePercent = new BigDecimal("0.05");
    private int weeklyMinDays = 6;
    private int weeklyMaxDays = 8;
    private int biweeklyMinDays = 13;
    private int biweeklyMaxDays = 15;
    private int monthlyMinDays = 25;
    private int monthlyMaxDays = 35;
    private int quarterlyMinDays = 85;
    private int quarterlyMaxDays = 100;
    private int yearlyMinDays = 350;
    private int yearlyMaxDays = 380;

    public BigDecimal getAmountTolerancePercent() {
        return amountTolerancePercent;
    }

    public void setAmountTolerancePercent(BigDecimal amountTolerancePercent) {
        this.amountTolerancePercent = amountTolerancePercent;
    }

    public int getWeeklyMinDays() {
        return weeklyMinDays;
    }

    public void setWeeklyMinDays(int weeklyMinDays) {
        this.weeklyMinDays = weeklyMinDays;
    }

    public int getWeeklyMaxDays() {
        return weeklyMaxDays;
    }

    public void setWeeklyMaxDays(int weeklyMaxDays) {
        this.weeklyMaxDays = weeklyMaxDays;
    }

    public int getBiweeklyMinDays() {
        return biweeklyMinDays;
    }

    public void setBiweeklyMinDays(int biweeklyMinDays) {
        this.biweeklyMinDays = biweeklyMinDays;
    }

    public int getBiweeklyMaxDays() {
        return biweeklyMaxDays;
    }

    public void setBiweeklyMaxDays(int biweeklyMaxDays) {
        this.biweeklyMaxDays = biweeklyMaxDays;
    }

    public int getMonthlyMinDays() {
        return monthlyMinDays;
    }

    public void setMonthlyMinDays(int monthlyMinDays) {
        this.monthlyMinDays = monthlyMinDays;
    }

    public int getMonthlyMaxDays() {
        return monthlyMaxDays;
    }

    public void setMonthlyMaxDays(int monthlyMaxDays) {
        this.monthlyMaxDays = monthlyMaxDays;
    }

    public int getQuarterlyMinDays() {
        return quarterlyMinDays;
    }

    public void setQuarterlyMinDays(int quarterlyMinDays) {
        this.quarterlyMinDays = quarterlyMinDays;
    }

    public int getQuarterlyMaxDays() {
        return quarterlyMaxDays;
    }

    public void setQuarterlyMaxDays(int quarterlyMaxDays) {
        this.quarterlyMaxDays = quarterlyMaxDays;
    }

    public int getYearlyMinDays() {
        return yearlyMinDays;
    }

    public void setYearlyMinDays(int yearlyMinDays) {
        this.yearlyMinDays = yearlyMinDays;
    }

    public int getYearlyMaxDays() {
        return yearlyMaxDays;
    }

    public void setYearlyMaxDays(int yearlyMaxDays) {
        this.yearlyMaxDays = yearlyMaxDays;
    }
}
