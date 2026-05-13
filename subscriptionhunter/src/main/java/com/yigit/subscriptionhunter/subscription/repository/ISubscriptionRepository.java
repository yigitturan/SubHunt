package com.yigit.subscriptionhunter.subscription.repository;

import com.yigit.subscriptionhunter.subscription.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/*
Bu repository Subscription tablosuna erismemizi saglar.
Spring Data JPA save(), findAll(), findById() gibi metotlari otomatik uretir.
 */
public interface ISubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByActiveTrue();
}
