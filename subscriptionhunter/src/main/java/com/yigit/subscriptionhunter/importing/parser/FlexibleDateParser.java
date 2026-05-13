package com.yigit.subscriptionhunter.importing.parser;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class FlexibleDateParser {

    private static final List<DateTimeFormatter> FORMATTERS = List.of(
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("dd.MM.yyyy"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy")
    );

    public LocalDate parse(String rawDate) {
        if (rawDate == null || rawDate.isBlank()) {
            throw new IllegalArgumentException("Tarih bos olamaz.");
        }

        String cleanedDate = rawDate.replace("\uFEFF", "").trim();

        for (DateTimeFormatter formatter : FORMATTERS) {
            try {
                return LocalDate.parse(cleanedDate, formatter);
            } catch (DateTimeParseException ignored) {
                // Bu format uymadiysa siradaki formati deniyoruz.
            }
        }

        throw new IllegalArgumentException("Tarih formati desteklenmiyor.");
    }
}
