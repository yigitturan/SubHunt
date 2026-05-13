package com.yigit.subscriptionhunter.subscription.controller;

import com.yigit.subscriptionhunter.subscription.entity.BillingCycle;
import com.yigit.subscriptionhunter.subscription.entity.Subscription;
import com.yigit.subscriptionhunter.subscription.mapper.SubscriptionResponseMapper;
import com.yigit.subscriptionhunter.subscription.service.ISubscriptionService;
import com.yigit.subscriptionhunter.subscription.service.SubscriptionDetectionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SubscriptionController.class)
@Import(SubscriptionResponseMapper.class)
class SubscriptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ISubscriptionService subscriptionService;

    @MockitoBean
    private SubscriptionDetectionService subscriptionDetectionService;

    @Test
    void detectSubscriptions_detectionSonucunuAciklayiciResponseIleDoner() throws Exception {
        // Arrange
        Subscription subscription = new Subscription(
                "Netflix",
                new BigDecimal("149.99"),
                "TRY",
                BillingCycle.MONTHLY,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 3, 1),
                3,
                0.90,
                true
        );
        subscription.setIntervalDays(List.of(31L, 28L));
        subscription.setAmountVariancePercent(new BigDecimal("0.00"));

        when(subscriptionDetectionService.detectAndSaveSubscriptions())
                .thenReturn(List.of(subscription));

        // Act & Assert
        mockMvc.perform(post("/api/subscriptions/detect"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].merchantName").value("Netflix"))
                .andExpect(jsonPath("$[0].billingCycle").value("MONTHLY"))
                .andExpect(jsonPath("$[0].matchedTransactionCount").value(3))
                .andExpect(jsonPath("$[0].intervalDays[0]").value(31))
                .andExpect(jsonPath("$[0].amountVariancePercent").value(0.00))
                .andExpect(jsonPath("$[0].detectionReason").value("Ayni merchant icin 3 benzer tutarli odeme bulundu. Odemeler aylik araliklarla tekrar ediyor. Maksimum tutar sapmasi %0.00."));
    }
}
