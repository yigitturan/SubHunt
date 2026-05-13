package com.yigit.subscriptionhunter.importing.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CurrencyParserTest {

    private final CurrencyParser parser = new CurrencyParser();

    @Test
    void parse_currencyKolonuVarsaOnuKullanir() {
        assertEquals("TRY", parser.parse("TL", "149.99"));
        assertEquals("USD", parser.parse("usd", "149.99"));
        assertEquals("EUR", parser.parse("EUR", "149.99"));
    }

    @Test
    void parse_currencyYoksaAmountIcindenTahminEder() {
        assertEquals("USD", parser.parse("", "$149.99"));
        assertEquals("EUR", parser.parse("", "€149,99"));
        assertEquals("TRY", parser.parse("", "149.99"));
    }
}
