package com.yigit.subscriptionhunter.importing.parser;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyAmountParserTest {

    private final MoneyAmountParser parser = new MoneyAmountParser();

    @Test
    void parse_farkliParaFormatlariniBigDecimalYapar() {
        assertEquals(new BigDecimal("149.99"), parser.parse("149.99"));
        assertEquals(new BigDecimal("149.99"), parser.parse("149,99"));
        assertEquals(new BigDecimal("149.99"), parser.parse("₺149,99"));
        assertEquals(new BigDecimal("1249.50"), parser.parse("1.249,50"));
        assertEquals(new BigDecimal("1249.50"), parser.parse("1,249.50"));
    }

    @Test
    void parse_hataliTutardaHataAtar() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse("TRY"));
    }
}
