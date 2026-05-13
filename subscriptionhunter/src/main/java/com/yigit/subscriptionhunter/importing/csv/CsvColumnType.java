package com.yigit.subscriptionhunter.importing.csv;

import java.util.Set;

// ilk satira gore eslestirme yapiyoruz
public enum CsvColumnType {
    DATE(Set.of("transactiondate", "date", "paymentdate", "trxdate")),
    MERCHANT(Set.of("merchantname", "merchant", "payee", "vendor")),
    AMOUNT(Set.of("amount", "value", "total", "tutar")),
    DESCRIPTION(Set.of("description", "details", "memo", "note", "aciklama")),
    CURRENCY(Set.of("currency", "ccy", "curr", "parabirimi")),
    TRANSACTION_TYPE(Set.of("transactiontype", "type", "direction", "debitcredit", "islemtipi", "harekettipi"));

    // her enum sabiti yanina bir alias seti tutuyor , constructor aliyor ve fielda yaziyor
    private final Set<String> aliases;

    // her enum sabiti yanina bir alias seti tutuyor , constructor aliyor ve fielda yaziyor
    CsvColumnType(Set<String> aliases) {
        this.aliases = aliases;
    }

    // "Bu header bana uyar mı?" sorusunun cevabı. CSV'den "Payment Date" gelirse,
    // normalize ile "paymentdate" haline getirip alias setinde aratıyoruz. Set.contains O(1) — hızlı.
    public boolean matches(String rawHeader) {
        return aliases.contains(normalize(rawHeader));
    }

    //}
    //Normalizasyon kuralı: null güvenliği, başında/sonunda boşluk varsa kırp, hepsini küçük harfe çevir,
    // sonra boşluk, alt çizgi ve tire karakterlerini sil. Böylece şu üçü de aynı şeye dönüşür:
    public static String normalize(String header) {
        if (header == null) return "";
        return header.replace("\uFEFF", "").trim().toLowerCase().replaceAll("[\\s_\\-]", "");
    }
}
