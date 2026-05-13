package com.yigit.subscriptionhunter.importing.parser;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FlexibleDateParserTest {

    private final FlexibleDateParser parser = new FlexibleDateParser();

    @Test
    void parse_desteklenenTarihFormatlariniOkur() {
        assertEquals(LocalDate.of(2026, 1, 31), parser.parse("2026-01-31"));
        assertEquals(LocalDate.of(2026, 1, 31), parser.parse("31/01/2026"));
        assertEquals(LocalDate.of(2026, 1, 31), parser.parse("31.01.2026"));
        assertEquals(LocalDate.of(2026, 1, 31), parser.parse("01/31/2026"));
    }

    @Test
    void parse_desteklenmeyenFormattaHataAtar() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse("31-01-2026"));
    }
}
