package com.yigit.subscriptionhunter.importing.parser;

import java.util.Locale;

public class CurrencyParser {

    public String parse(String rawCurrency, String rawAmount) {
        String explicitCurrency = normalizeCurrency(rawCurrency);

        if (!explicitCurrency.isBlank()) {
            return explicitCurrency;
        }

        return inferFromAmount(rawAmount);
    }

    private String normalizeCurrency(String rawCurrency) {
        if (rawCurrency == null || rawCurrency.isBlank()) {
            return "";
        }

        String normalized = rawCurrency.trim().toUpperCase(Locale.ROOT);

        return switch (normalized) {
            case "TRY", "TL", "₺" -> "TRY";
            case "USD", "$" -> "USD";
            case "EUR", "€" -> "EUR";
            case "GBP", "£" -> "GBP";
            default -> normalized.length() == 3 ? normalized : "";
        };
    }

    private String inferFromAmount(String rawAmount) {
        if (rawAmount == null) {
            return "TRY";
        }

        if (rawAmount.contains("$")) {
            return "USD";
        }

        if (rawAmount.contains("€")) {
            return "EUR";
        }

        if (rawAmount.contains("£")) {
            return "GBP";
        }

        return "TRY";
    }
}
