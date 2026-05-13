package com.yigit.subscriptionhunter.subscription.service.impl;

import com.yigit.subscriptionhunter.subscription.dto.SubscriptionResponseDto;
import com.yigit.subscriptionhunter.subscription.entity.Subscription;
import com.yigit.subscriptionhunter.subscription.mapper.SubscriptionResponseMapper;
import com.yigit.subscriptionhunter.subscription.repository.ISubscriptionRepository;
import com.yigit.subscriptionhunter.subscription.service.ISubscriptionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubscriptionServiceImpl implements ISubscriptionService {

    private final ISubscriptionRepository subscriptionRepository;
    private final SubscriptionResponseMapper subscriptionResponseMapper;

    public SubscriptionServiceImpl(
            ISubscriptionRepository subscriptionRepository,
            SubscriptionResponseMapper subscriptionResponseMapper
    ) {
        this.subscriptionRepository = subscriptionRepository;
        this.subscriptionResponseMapper = subscriptionResponseMapper;
    }

    @Override
    public List<SubscriptionResponseDto> getActiveSubscriptions() {
        List<Subscription> subscriptions = subscriptionRepository.findByActiveTrue();
        return subscriptions.stream()
                .map(subscriptionResponseMapper::toResponseDto)
                .toList();
    }
}
