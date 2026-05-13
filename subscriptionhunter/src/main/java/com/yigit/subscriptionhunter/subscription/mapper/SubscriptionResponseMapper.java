package com.yigit.subscriptionhunter.subscription.mapper;

import com.yigit.subscriptionhunter.subscription.dto.SubscriptionResponseDto;
import com.yigit.subscriptionhunter.subscription.entity.Subscription;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionResponseMapper {

    public SubscriptionResponseDto toResponseDto(Subscription subscription) {
        return new SubscriptionResponseDto(
                subscription.getId(),
                subscription.getMerchantName(),
                subscription.getAverageAmount(),
                subscription.getCurrency(),
                subscription.getBillingCycle(),
                subscription.getFirstSeenDate(),
                subscription.getLastSeenDate(),
                subscription.getOccurrenceCount(),
                subscription.getOccurrenceCount(),
                subscription.getMatchedTransactionIds(),
                subscription.getIntervalDays(),
                subscription.getAmountVariancePercent(),
                subscription.getConfidenceScore(),
                buildDetectionReason(subscription),
                subscription.isActive()
        );
    }

    private String buildDetectionReason(Subscription subscription) {
        return "Ayni merchant icin "
                + subscription.getOccurrenceCount()
                + " benzer tutarli odeme bulundu. Odemeler "
                + billingCycleDescription(subscription)
                + " tekrar ediyor. Maksimum tutar sapmasi %"
                + subscription.getAmountVariancePercent()
                + ".";
    }

    private String billingCycleDescription(Subscription subscription) {
        return switch (subscription.getBillingCycle()) {
            case WEEKLY -> "haftalik araliklarla";
            case BIWEEKLY -> "iki haftalik araliklarla";
            case MONTHLY -> "aylik araliklarla";
            case QUARTERLY -> "uc aylik araliklarla";
            case YEARLY -> "yillik araliklarla";
            case UNKNOWN -> "duzensiz araliklarla";
        };
    }
}
