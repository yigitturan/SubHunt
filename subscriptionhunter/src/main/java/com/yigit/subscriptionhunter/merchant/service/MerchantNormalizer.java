package com.yigit.subscriptionhunter.merchant.service;

import org.springframework.stereotype.Service;

@Service
public class MerchantNormalizer {

    public String normalize(String rawMerchantName) {
        if (rawMerchantName == null || rawMerchantName.isBlank()) {
            return rawMerchantName;
        }

        // Banka aciklamalarindaki ayiricilari bosluga ceviriyoruz.
        String cleaned = rawMerchantName.trim()
                .replaceAll("[_*./-]+", " ")
                .replaceAll("\\s+", " ")
                .trim();

        // Sirket ekleri merchant kimligini bozmasin diye temizlenir.
        cleaned = cleaned.replaceAll("(?i)\\b(LLC|INC|LTD|CO|COMPANY)\\b", "")
                .replaceAll("\\s+", " ")
                .trim();

        String upper = cleaned.toUpperCase();


        if (upper.contains("NETFLIX")) {
            return "Netflix";
        }

        if (upper.contains("SPOTIFY")) {
            return "Spotify";
        }

        if (upper.contains("AMZN") || upper.contains("AMAZON")) {
            return "Amazon";
        }

        return cleaned;
    }
}
