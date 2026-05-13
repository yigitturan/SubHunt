package com.yigit.subscriptionhunter.importing.parser;

import com.yigit.subscriptionhunter.entity.TransactionType;

import java.util.Locale;

public class TransactionTypeParser {

    public TransactionType parse(String rawType, String rawAmount) {
        TransactionType explicitType = parseExplicitType(rawType);

        if (explicitType != null) {
            return explicitType;
        }

        return parseFromAmountSign(rawAmount);
    }

    private TransactionType parseExplicitType(String rawType) {
        if (rawType == null || rawType.isBlank()) {
            return null;
        }

        String normalized = rawType.trim().toLowerCase(Locale.ROOT).replaceAll("[\\s_\\-]", "");

        if (normalized.contains("credit")
                || normalized.equals("cr")
                || normalized.contains("income")
                || normalized.contains("refund")
                || normalized.contains("iade")) {
            return TransactionType.CREDIT;
        }

        if (normalized.contains("debit")
                || normalized.equals("dr")
                || normalized.contains("payment")
                || normalized.contains("purchase")
                || normalized.contains("expense")
                || normalized.contains("gider")) {
            return TransactionType.DEBIT;
        }

        return null;
    }

    private TransactionType parseFromAmountSign(String rawAmount) {
        if (rawAmount != null && rawAmount.trim().startsWith("+")) {
            return TransactionType.CREDIT;
        }

        // Banka export'larinda giderler bazen negatif, bazen pozitif gelir.
        // Emin degilsek eski davranisi koruyup DEBIT kabul ediyoruz.
        return TransactionType.DEBIT;
    }
}
