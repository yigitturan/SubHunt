package com.yigit.subscriptionhunter.subscription.service;

import com.yigit.subscriptionhunter.subscription.dto.SubscriptionResponseDto;

import java.util.List;

public interface ISubscriptionService {

    List<SubscriptionResponseDto> getActiveSubscriptions();
}
