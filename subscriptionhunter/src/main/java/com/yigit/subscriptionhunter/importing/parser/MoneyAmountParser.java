package com.yigit.subscriptionhunter.importing.parser;

import java.math.BigDecimal;

public class MoneyAmountParser {

    public BigDecimal parse(String rawAmount) {
        if (rawAmount == null || rawAmount.isBlank()) {
            throw new IllegalArgumentException("Tutar bos olamaz.");
        }

        String cleanedAmount = rawAmount
                .replace("\uFEFF", "")
                .replaceAll("[^0-9,.-]", "")
                .trim();

        if (cleanedAmount.isBlank() || cleanedAmount.equals("-")) {
            throw new IllegalArgumentException("Tutar formati hatali.");
        }

        String normalizedAmount = normalizeSeparators(cleanedAmount);

        return new BigDecimal(normalizedAmount);
    }

    private String normalizeSeparators(String amount) {
        int lastCommaIndex = amount.lastIndexOf(",");
        int lastDotIndex = amount.lastIndexOf(".");

        if (lastCommaIndex >= 0 && lastDotIndex >= 0) {
            if (lastCommaIndex > lastDotIndex) {
                return amount.replace(".", "").replace(",", ".");
            }

            return amount.replace(",", "");
        }

        if (lastCommaIndex >= 0) {
            return normalizeSingleSeparator(amount, ",");
        }

        if (lastDotIndex >= 0) {
            return normalizeSingleSeparator(amount, ".");
        }

        return amount;
    }

    private String normalizeSingleSeparator(String amount, String separator) {
        int separatorIndex = amount.lastIndexOf(separator);
        int digitsAfterSeparator = amount.length() - separatorIndex - 1;

        if (digitsAfterSeparator == 3) {
            return amount.replace(separator, "");
        }

        if (separator.equals(",")) {
            return amount.replace(",", ".");
        }

        return amount;
    }
}
