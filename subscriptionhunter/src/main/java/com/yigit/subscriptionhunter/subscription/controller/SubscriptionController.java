package com.yigit.subscriptionhunter.subscription.controller;

import com.yigit.subscriptionhunter.subscription.dto.SubscriptionResponseDto;
import com.yigit.subscriptionhunter.subscription.entity.Subscription;
import com.yigit.subscriptionhunter.subscription.mapper.SubscriptionResponseMapper;
import com.yigit.subscriptionhunter.subscription.service.SubscriptionDetectionService;
import com.yigit.subscriptionhunter.subscription.service.ISubscriptionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final ISubscriptionService subscriptionService;
    private final SubscriptionDetectionService subscriptionDetectionService;
    private final SubscriptionResponseMapper subscriptionResponseMapper;

    public SubscriptionController(
            ISubscriptionService subscriptionService,
            SubscriptionDetectionService subscriptionDetectionService,
            SubscriptionResponseMapper subscriptionResponseMapper
    ) {
        this.subscriptionService = subscriptionService;
        this.subscriptionDetectionService = subscriptionDetectionService;
        this.subscriptionResponseMapper = subscriptionResponseMapper;
    }

    @GetMapping
    public List<SubscriptionResponseDto> getActiveSubscriptions() {
        return subscriptionService.getActiveSubscriptions();
    }

    @PostMapping("/detect")
    public List<SubscriptionResponseDto> detectSubscriptions() {
        List<Subscription> subscriptions = subscriptionDetectionService.detectAndSaveSubscriptions();
        return toResponseDtos(subscriptions);
    }

    private List<SubscriptionResponseDto> toResponseDtos(List<Subscription> subscriptions) {
        return subscriptions.stream()
                .map(subscriptionResponseMapper::toResponseDto)
                .toList();
    }
}
