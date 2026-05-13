package com.yigit.subscriptionhunter.subscription.service;

import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.entity.TransactionType;
import com.yigit.subscriptionhunter.repository.ITransactionRecordRepository;
import com.yigit.subscriptionhunter.subscription.config.SubscriptionDetectionProperties;
import com.yigit.subscriptionhunter.subscription.entity.BillingCycle;
import com.yigit.subscriptionhunter.subscription.entity.Subscription;
import com.yigit.subscriptionhunter.subscription.repository.ISubscriptionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SubscriptionDetectionService {

    private final ITransactionRecordRepository transactionRecordRepository;
    private final ISubscriptionRepository subscriptionRepository;
    private final SubscriptionDetectionProperties detectionProperties;

    public SubscriptionDetectionService(
            ITransactionRecordRepository transactionRecordRepository,
            ISubscriptionRepository subscriptionRepository,
            SubscriptionDetectionProperties detectionProperties
    ) {
        this.transactionRecordRepository = transactionRecordRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.detectionProperties = detectionProperties;
    }

    public List<Subscription> detectSubscriptions() {
        List<TransactionRecord> debitTransactions =
                transactionRecordRepository.findByTransactionTypeOrderByMerchantNameAscTransactionDateAsc(TransactionType.DEBIT);

        Map<String, List<TransactionRecord>> transactionsByMerchant = groupByMerchant(debitTransactions);
        List<Subscription> detectedSubscriptions = new ArrayList<>();

        for (List<TransactionRecord> merchantTransactions : transactionsByMerchant.values()) {
            List<List<TransactionRecord>> amountGroups = groupBySimilarAmount(merchantTransactions);

            for (List<TransactionRecord> amountGroup : amountGroups) {
                if (amountGroup.size() < 2) {
                    continue;
                }

                Subscription subscription = detectForTransactions(amountGroup);

                if (subscription != null) {
                    detectedSubscriptions.add(subscription);
                }
            }
        }

        return detectedSubscriptions;
    }

    public List<Subscription> detectAndSaveSubscriptions() {
        List<Subscription> detectedSubscriptions = detectSubscriptions();

        // Detection sonucu her calistiginda bastan uretilir.
        subscriptionRepository.deleteAll();

        return subscriptionRepository.saveAll(detectedSubscriptions);
    }

    private Map<String, List<TransactionRecord>> groupByMerchant(List<TransactionRecord> transactions) {
        Map<String, List<TransactionRecord>> groupedTransactions = new LinkedHashMap<>();

        for (TransactionRecord transaction : transactions) {
            groupedTransactions
                    .computeIfAbsent(transaction.getMerchantName(), key -> new ArrayList<>())
                    .add(transaction);
        }

        return groupedTransactions;
    }

    private List<List<TransactionRecord>> groupBySimilarAmount(List<TransactionRecord> transactions) {
        List<List<TransactionRecord>> amountGroups = new ArrayList<>();

        for (TransactionRecord transaction : transactions) {
            boolean addedToGroup = false;

            for (List<TransactionRecord> amountGroup : amountGroups) {
                BigDecimal groupAverageAmount = calculateAverageAmount(amountGroup);

                if (amountIsClose(transaction.getAmount(), groupAverageAmount)) {
                    amountGroup.add(transaction);
                    addedToGroup = true;
                    break;
                }
            }

            if (!addedToGroup) {
                List<TransactionRecord> newGroup = new ArrayList<>();
                newGroup.add(transaction);
                amountGroups.add(newGroup);
            }
        }

        return amountGroups;
    }

    private Subscription detectForTransactions(List<TransactionRecord> transactions) {
        BigDecimal averageAmount = calculateAverageAmount(transactions);

        if (!amountsAreClose(transactions, averageAmount)) {
            return null;
        }

        List<Long> intervalDays = calculateIntervalDays(transactions);
        BillingCycle billingCycle = detectBillingCycle(intervalDays);

        if (billingCycle == BillingCycle.UNKNOWN) {
            return null;
        }

        BigDecimal amountVariancePercent = calculateAmountVariancePercent(transactions, averageAmount);
        double confidenceScore = calculateConfidenceScore(transactions.size(), amountVariancePercent);
        TransactionRecord firstTransaction = transactions.get(0);
        TransactionRecord lastTransaction = transactions.get(transactions.size() - 1);

        Subscription subscription = new Subscription(
                firstTransaction.getMerchantName(),
                averageAmount,
                firstTransaction.getCurrency(),
                billingCycle,
                firstTransaction.getTransactionDate(),
                lastTransaction.getTransactionDate(),
                transactions.size(),
                confidenceScore,
                true
        );
        subscription.setIntervalDays(intervalDays);
        subscription.setAmountVariancePercent(amountVariancePercent);
        subscription.setMatchedTransactionIds(extractTransactionIds(transactions));

        return subscription;
    }

    private BigDecimal calculateAverageAmount(List<TransactionRecord> transactions) {
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (TransactionRecord transaction : transactions) {
            totalAmount = totalAmount.add(transaction.getAmount());
        }

        return totalAmount.divide(BigDecimal.valueOf(transactions.size()), 2, RoundingMode.HALF_UP);
    }

    private boolean amountsAreClose(List<TransactionRecord> transactions, BigDecimal averageAmount) {
        for (TransactionRecord transaction : transactions) {
            if (!amountIsClose(transaction.getAmount(), averageAmount)) {
                return false;
            }
        }

        return true;
    }

    private boolean amountIsClose(BigDecimal amount, BigDecimal targetAmount) {
        BigDecimal allowedDifference = targetAmount.multiply(detectionProperties.getAmountTolerancePercent());
        BigDecimal actualDifference = amount.subtract(targetAmount).abs();

        return actualDifference.compareTo(allowedDifference) <= 0;
    }

    private List<Long> calculateIntervalDays(List<TransactionRecord> transactions) {
        List<Long> dayDifferences = new ArrayList<>();

        for (int i = 1; i < transactions.size(); i++) {
            long days = ChronoUnit.DAYS.between(
                    transactions.get(i - 1).getTransactionDate(),
                    transactions.get(i).getTransactionDate()
            );
            dayDifferences.add(days);
        }

        return dayDifferences;
    }

    private BillingCycle detectBillingCycle(List<Long> dayDifferences) {
        if (allDaysBetween(dayDifferences, detectionProperties.getWeeklyMinDays(), detectionProperties.getWeeklyMaxDays())) {
            return BillingCycle.WEEKLY;
        }

        if (allDaysBetween(dayDifferences, detectionProperties.getBiweeklyMinDays(), detectionProperties.getBiweeklyMaxDays())) {
            return BillingCycle.BIWEEKLY;
        }

        if (allDaysBetween(dayDifferences, detectionProperties.getMonthlyMinDays(), detectionProperties.getMonthlyMaxDays())) {
            return BillingCycle.MONTHLY;
        }

        if (allDaysBetween(dayDifferences, detectionProperties.getQuarterlyMinDays(), detectionProperties.getQuarterlyMaxDays())) {
            return BillingCycle.QUARTERLY;
        }

        if (allDaysBetween(dayDifferences, detectionProperties.getYearlyMinDays(), detectionProperties.getYearlyMaxDays())) {
            return BillingCycle.YEARLY;
        }

        return BillingCycle.UNKNOWN;
    }

    private boolean allDaysBetween(List<Long> dayDifferences, int minDays, int maxDays) {
        for (Long dayDifference : dayDifferences) {
            if (dayDifference < minDays || dayDifference > maxDays) {
                return false;
            }
        }

        return true;
    }

    private BigDecimal calculateAmountVariancePercent(List<TransactionRecord> transactions, BigDecimal averageAmount) {
        BigDecimal maxDifference = BigDecimal.ZERO;

        for (TransactionRecord transaction : transactions) {
            BigDecimal difference = transaction.getAmount().subtract(averageAmount).abs();

            if (difference.compareTo(maxDifference) > 0) {
                maxDifference = difference;
            }
        }

        if (averageAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return maxDifference
                .divide(averageAmount, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private List<Long> extractTransactionIds(List<TransactionRecord> transactions) {
        List<Long> transactionIds = new ArrayList<>();

        for (TransactionRecord transaction : transactions) {
            if (transaction.getId() != null) {
                transactionIds.add(transaction.getId());
            }
        }

        return transactionIds;
    }

    private double calculateConfidenceScore(int occurrenceCount, BigDecimal amountVariancePercent) {
        double occurrenceScore;

        if (occurrenceCount >= 4) {
            occurrenceScore = 0.85;
        } else if (occurrenceCount == 3) {
            occurrenceScore = 0.75;
        } else {
            occurrenceScore = 0.60;
        }

        double amountScore = amountVariancePercent.compareTo(BigDecimal.ONE) <= 0 ? 0.10 : 0.05;
        double intervalScore = 0.05;

        return Math.min(1.0, occurrenceScore + amountScore + intervalScore);
    }
}
