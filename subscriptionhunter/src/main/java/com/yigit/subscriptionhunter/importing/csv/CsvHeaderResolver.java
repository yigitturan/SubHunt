package com.yigit.subscriptionhunter.importing.csv;

import java.util.EnumMap;
import java.util.Map;
import com.yigit.subscriptionhunter.exception.CsvFormatException;

//Sınıf final — kimse miras almasın, basit kalsın. İçindeki tek state,
// "Hangi kolon tipi hangi index'te?" haritası. Anahtar bir CsvColumnType (DATE, MERCHANT...),
// değer bir int (kolonun sırası). Bu harita constructor'da bir kez doldurulup final olduğu için
// bir daha değişmez — immutable yapı.
public final class CsvHeaderResolver {

    private final Map<CsvColumnType, Integer> indexByType;

    // ilk satir ile analiz ve hata kontrolu
    public CsvHeaderResolver(String headerLine) {
        this(splitHeaderLine(headerLine));
    }

    public CsvHeaderResolver(String[] headers) {
        if (headers == null || headers.length == 0) {
            throw new CsvFormatException("CSV header satiri bos olamaz");
        }

        Map<CsvColumnType, Integer> map = new EnumMap<>(CsvColumnType.class);
        //İşin kalbi burası. Çift döngü:
        //
        //Dış döngü: header'daki her kolon (i = kolonun pozisyonu)
        //İç döngü: bizim bildiğimiz her tip (DATE, MERCHANT, AMOUNT, DESCRIPTION)
        for (int i = 0; i < headers.length; i++) {
            for (CsvColumnType type : CsvColumnType.values()) {
                if (type.matches(headers[i])) {
                    map.putIfAbsent(type, i);
                }
            }
        }
        //Map dolduktan sonra zorunlu üç kolonun gerçekten orada olduğunu doğruluyoruz. DESCRIPTION yok
        // çünkü opsiyonel — kullanıcı description'sız CSV de gönderebilir.
        // Üçü de varsa harita kalıcı field'a yazılıyor.
        requireColumn(map, CsvColumnType.DATE,     "tarih (date/transactionDate)");
        requireColumn(map, CsvColumnType.MERCHANT, "merchant (merchantName/merchant)");
        requireColumn(map, CsvColumnType.AMOUNT,   "tutar (amount)");
        this.indexByType = map;
    }

    private static String[] splitHeaderLine(String headerLine) {
        if (headerLine == null || headerLine.isBlank()) {
            throw new CsvFormatException("CSV header satiri bos olamaz");
        }

        return headerLine.split(",");
    }
    //Zorunluluk kontrolünü ufak bir private helper'a almak,
    //üç kontrolün copy-paste olmasını engelliyor.
    // label parametresi kullanıcıya gösterilecek metin — "DATE" demek yerine
    // "tarih (date/transactionDate)" demek daha anlaşılır.
    private void requireColumn(Map<CsvColumnType, Integer> map, CsvColumnType type, String label) {
        if (!map.containsKey(type)) {
            throw new CsvFormatException("CSV format hatasi. Zorunlu kolon bulunamadi: " + label);
        }
    }
    //Opsiyonel kolonların var olup olmadığını sormak için.
    // Şu an servis bunu kullanmıyor ama description için ilerde "varsa şunu yap" mantığı eklemek istersen elinde hazır.
    public boolean has(CsvColumnType type) {
        return indexByType.containsKey(type);
    }

    //Çalışma anında en sık çağrılan metot. Bir veri satırı (row) ve bir tip alıyor, o tipin değerini döndürüyor.
    public String value(String[] row, CsvColumnType type) {
        Integer idx = indexByType.get(type);
        if (idx == null || idx >= row.length) return "";
        return row[idx].trim();
    }
}
