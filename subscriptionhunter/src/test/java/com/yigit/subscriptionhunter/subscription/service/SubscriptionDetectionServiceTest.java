package com.yigit.subscriptionhunter.subscription.service;

import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.entity.TransactionType;
import com.yigit.subscriptionhunter.repository.ITransactionRecordRepository;
import com.yigit.subscriptionhunter.subscription.config.SubscriptionDetectionProperties;
import com.yigit.subscriptionhunter.subscription.entity.BillingCycle;
import com.yigit.subscriptionhunter.subscription.entity.Subscription;
import com.yigit.subscriptionhunter.subscription.repository.ISubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionDetectionServiceTest {

    @Mock
    private ITransactionRecordRepository transactionRecordRepository;

    @Mock
    private ISubscriptionRepository subscriptionRepository;

    @Spy
    private SubscriptionDetectionProperties detectionProperties = new SubscriptionDetectionProperties();

    @InjectMocks
    private SubscriptionDetectionService subscriptionDetectionService;

    @Test
    void detectSubscriptions_aylikTekrarEdenOdemeyiYakala() {
        // Arrange
        when(transactionRecordRepository.findByTransactionTypeOrderByMerchantNameAscTransactionDateAsc(TransactionType.DEBIT))
                .thenReturn(List.of(
                        transaction("Netflix", "149.99", LocalDate.of(2026, 1, 1)),
                        transaction("Netflix", "149.99", LocalDate.of(2026, 2, 1)),
                        transaction("Netflix", "149.99", LocalDate.of(2026, 3, 1))
                ));

        // Act
        List<Subscription> subscriptions = subscriptionDetectionService.detectSubscriptions();

        // Assert
        assertEquals(1, subscriptions.size());
        assertEquals("Netflix", subscriptions.get(0).getMerchantName());
        assertEquals(BillingCycle.MONTHLY, subscriptions.get(0).getBillingCycle());
        assertEquals(3, subscriptions.get(0).getOccurrenceCount());
        assertEquals(new BigDecimal("149.99"), subscriptions.get(0).getAverageAmount());
        assertEquals(List.of(31L, 28L), subscriptions.get(0).getIntervalDays());
        assertEquals(new BigDecimal("0.00"), subscriptions.get(0).getAmountVariancePercent());
    }

    @Test
    void detectSubscriptions_ikiHaftalikOdemeyiYakala() {
        // Arrange
        when(transactionRecordRepository.findByTransactionTypeOrderByMerchantNameAscTransactionDateAsc(TransactionType.DEBIT))
                .thenReturn(List.of(
                        transaction("Gym", "300.00", LocalDate.of(2026, 1, 1)),
                        transaction("Gym", "300.00", LocalDate.of(2026, 1, 15)),
                        transaction("Gym", "300.00", LocalDate.of(2026, 1, 29))
                ));

        // Act
        List<Subscription> subscriptions = subscriptionDetectionService.detectSubscriptions();

        // Assert
        assertEquals(1, subscriptions.size());
        assertEquals(BillingCycle.BIWEEKLY, subscriptions.get(0).getBillingCycle());
    }

    @Test
    void detectSubscriptions_duzensizTarihleriAbonelikSaymaz() {
        // Arrange
        when(transactionRecordRepository.findByTransactionTypeOrderByMerchantNameAscTransactionDateAsc(TransactionType.DEBIT))
                .thenReturn(List.of(
                        transaction("Random Store", "100.00", LocalDate.of(2026, 1, 1)),
                        transaction("Random Store", "100.00", LocalDate.of(2026, 1, 11)),
                        transaction("Random Store", "100.00", LocalDate.of(2026, 3, 2))
                ));

        // Act
        List<Subscription> subscriptions = subscriptionDetectionService.detectSubscriptions();

        // Assert
        assertTrue(subscriptions.isEmpty());
    }

    @Test
    void detectSubscriptions_amazonAlisverisleriAmazonAboneliginiBozmaz() {
        // Arrange
        when(transactionRecordRepository.findByTransactionTypeOrderByMerchantNameAscTransactionDateAsc(TransactionType.DEBIT))
                .thenReturn(List.of(
                        transaction("Amazon", "39.99", LocalDate.of(2026, 1, 1)),
                        transaction("Amazon", "840.00", LocalDate.of(2026, 1, 12)),
                        transaction("Amazon", "39.99", LocalDate.of(2026, 2, 1)),
                        transaction("Amazon", "1250.00", LocalDate.of(2026, 2, 9)),
                        transaction("Amazon", "39.99", LocalDate.of(2026, 3, 1))
                ));

        // Act
        List<Subscription> subscriptions = subscriptionDetectionService.detectSubscriptions();

        // Assert
        assertEquals(1, subscriptions.size());
        assertEquals("Amazon", subscriptions.get(0).getMerchantName());
        assertEquals(BillingCycle.MONTHLY, subscriptions.get(0).getBillingCycle());
        assertEquals(new BigDecimal("39.99"), subscriptions.get(0).getAverageAmount());
        assertEquals(3, subscriptions.get(0).getOccurrenceCount());
    }

    @Test
    void detectAndSaveSubscriptions_eskiSonuclariTemizleyipBastanKaydeder() {
        // Arrange
        when(transactionRecordRepository.findByTransactionTypeOrderByMerchantNameAscTransactionDateAsc(TransactionType.DEBIT))
                .thenReturn(List.of(
                        transaction("Netflix", "149.99", LocalDate.of(2026, 1, 1)),
                        transaction("Netflix", "149.99", LocalDate.of(2026, 2, 1)),
                        transaction("Netflix", "149.99", LocalDate.of(2026, 3, 1))
                ));

        when(subscriptionRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        List<Subscription> subscriptions = subscriptionDetectionService.detectAndSaveSubscriptions();

        // Assert
        verify(subscriptionRepository).deleteAll();
        assertEquals(1, subscriptions.size());
        assertEquals("Netflix", subscriptions.get(0).getMerchantName());
    }

    private TransactionRecord transaction(String merchantName, String amount, LocalDate transactionDate) {
        TransactionRecord transactionRecord = new TransactionRecord(
                transactionDate,
                merchantName,
                new BigDecimal(amount),
                "test transaction"
        );
        transactionRecord.setTransactionType(TransactionType.DEBIT);

        return transactionRecord;
    }
}
