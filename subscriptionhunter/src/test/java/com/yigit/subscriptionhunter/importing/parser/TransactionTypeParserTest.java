package com.yigit.subscriptionhunter.importing.parser;

import com.yigit.subscriptionhunter.entity.TransactionType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionTypeParserTest {

    private final TransactionTypeParser parser = new TransactionTypeParser();

    @Test
    void parse_typeKolonuVarsaOnuKullanir() {
        assertEquals(TransactionType.DEBIT, parser.parse("debit", "149.99"));
        assertEquals(TransactionType.CREDIT, parser.parse("credit", "149.99"));
        assertEquals(TransactionType.CREDIT, parser.parse("refund", "149.99"));
    }

    @Test
    void parse_typeYoksaAmountIsaretindenVeyaDefaulttanKararVerir() {
        assertEquals(TransactionType.CREDIT, parser.parse("", "+149.99"));
        assertEquals(TransactionType.DEBIT, parser.parse("", "-149.99"));
        assertEquals(TransactionType.DEBIT, parser.parse("", "149.99"));
    }
}
