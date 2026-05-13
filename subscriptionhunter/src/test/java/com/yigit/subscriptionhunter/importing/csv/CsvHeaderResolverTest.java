package com.yigit.subscriptionhunter.importing.csv;

import com.yigit.subscriptionhunter.exception.CsvFormatException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CsvHeaderResolverTest {

    @Test
    void standartHeaderDogruDegerleriDoner() {
        // Arrange
        String header = "transactionDate,merchantName,amount,description";
        String[] row  = {"2026-05-10", "Netflix", "9.99", "abonelik"};

        // Act
        CsvHeaderResolver resolver = new CsvHeaderResolver(header);

        // Assert
        assertEquals("2026-05-10", resolver.value(row, CsvColumnType.DATE));
        assertEquals("Netflix",    resolver.value(row, CsvColumnType.MERCHANT));
        assertEquals("9.99",       resolver.value(row, CsvColumnType.AMOUNT));
        assertEquals("abonelik",   resolver.value(row, CsvColumnType.DESCRIPTION));
    }

    @Test
    void kolonSirasiKarisikOlsaBileDogruDegerleriDoner() {
        // Arrange — amount başta, date sonra
        String header = "amount,date,merchantName,description";
        String[] row  = {"9.99", "2026-05-10", "Spotify", "muzik"};

        // Act
        CsvHeaderResolver resolver = new CsvHeaderResolver(header);

        // Assert
        assertEquals("9.99",       resolver.value(row, CsvColumnType.AMOUNT));
        assertEquals("2026-05-10", resolver.value(row, CsvColumnType.DATE));
        assertEquals("Spotify",    resolver.value(row, CsvColumnType.MERCHANT));
        assertEquals("muzik",      resolver.value(row, CsvColumnType.DESCRIPTION));
    }

    @Test
    void boslukluVeBuyukHarfliHeaderNormalizeEdilir() {
        // Arrange
        String header = "Payment Date,Merchant,Amount,Details";
        String[] row  = {"2026-05-10", "Amazon", "19.99", "kitap"};

        // Act
        CsvHeaderResolver resolver = new CsvHeaderResolver(header);

        // Assert
        assertEquals("2026-05-10", resolver.value(row, CsvColumnType.DATE));
        assertEquals("Amazon",     resolver.value(row, CsvColumnType.MERCHANT));
        assertEquals("19.99",      resolver.value(row, CsvColumnType.AMOUNT));
        assertEquals("kitap",      resolver.value(row, CsvColumnType.DESCRIPTION));
    }

    @Test
    void bomIleGelenHeaderNormalizeEdilir() {
        // Arrange
        String header = "\uFEFFdate,merchant,amount";
        String[] row = {"2026-05-10", "Netflix", "9.99"};

        // Act
        CsvHeaderResolver resolver = new CsvHeaderResolver(header);

        // Assert
        assertEquals("2026-05-10", resolver.value(row, CsvColumnType.DATE));
    }

    @Test
    void descriptionKolonuYokOlsaBileResolverKurulur() {
        // Arrange
        String header = "date,merchant,amount";
        String[] row  = {"2026-05-10", "Netflix", "9.99"};

        // Act
        CsvHeaderResolver resolver = new CsvHeaderResolver(header);

        // Assert
        assertTrue(resolver.has(CsvColumnType.DATE));
        assertTrue(resolver.has(CsvColumnType.MERCHANT));
        assertTrue(resolver.has(CsvColumnType.AMOUNT));
        assertFalse(resolver.has(CsvColumnType.DESCRIPTION));
        // description sorulduğunda boş string dönmeli, patlamamalı
        assertEquals("", resolver.value(row, CsvColumnType.DESCRIPTION));
    }

    @Test
    void zorunluKolonEksikseHataAtilir() {
        // Arrange — amount yok
        String header = "date,merchant";

        CsvFormatException ex = assertThrows(
                CsvFormatException.class,
                () -> new CsvHeaderResolver(header)
        );
        assertTrue(ex.getMessage().contains("tutar"));
    }
}
