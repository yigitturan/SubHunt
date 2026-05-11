package com.yigit.subscriptionhunter.service.impl;

import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.repository.ITransactionRecordRepository;
import com.yigit.subscriptionhunter.service.ITransactionImportService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.yigit.subscriptionhunter.dto.TransactionRecordResponseDto;

import com.yigit.subscriptionhunter.csv.CsvColumnType;
import com.yigit.subscriptionhunter.csv.CsvHeaderResolver;

import com.yigit.subscriptionhunter.exception.CsvFormatException;

@Service
public class TransactionImportServiceImpl implements ITransactionImportService {

    // service class i db ye direk sql yazarak gitmiyor, repository uzerinden gidiyor
    private final ITransactionRecordRepository transactionRecordRepository;

    public TransactionImportServiceImpl(ITransactionRecordRepository transactionRecordRepository) {
        this.transactionRecordRepository = transactionRecordRepository;
    }


    //Kullanıcının yüklediği CSV dosyasını al → satır satır oku →
    // her satırı TransactionRecord nesnesine çevir → database’e kaydet → kaydedilenleri liste olarak geri döndür.
    @Override
    public List<TransactionRecordResponseDto> importCsv(MultipartFile file) {

        //Burada boş bir liste oluşturuyoruz. - cvs icinden birden fazla islem olabilir (netflix,spotify..)
        List<TransactionRecordResponseDto> savedTransactions = new ArrayList<>();

        try {
            //cvs dosyasini oku
            BufferedReader reader = new BufferedReader( // dosyayi satir satir okumamizi saglar
                    new InputStreamReader(file.getInputStream()) // icerigi akisa cagir
            );

            String line; // okunan her satiri gecici olarak tutan degisken
            CsvHeaderResolver resolver = null;
            int lineNumber = 1; // cvs de kacinci satirda oldugumuzu takip etmek

            //dosyayi satir satir okuyan dongu
            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (resolver == null) {                  // YENI — eski isFirstLine bloğunun yerine
                    resolver = new CsvHeaderResolver(line);
                    continue;
                }

                // csv satirini virgule gore parcala
                String[] values = line.split(",");

                String dateRaw     = resolver.value(values, CsvColumnType.DATE);
                String merchantRaw = resolver.value(values, CsvColumnType.MERCHANT);
                String amountRaw   = resolver.value(values, CsvColumnType.AMOUNT);

                if (dateRaw.isBlank()) {
                    throw new CsvFormatException("CSV format hatasi. Satir: " + lineNumber + " Islem tarihi bos olamaz.");
                }
                if (merchantRaw.isBlank()) {
                    throw new CsvFormatException("CSV format hatasi. Satir: " + lineNumber + " Merchant name bos olamaz.");
                }
                if (amountRaw.isBlank()) {
                    throw new CsvFormatException("CSV format hatasi. Satir: " + lineNumber + " Tutar bos olamaz.");
                }

                LocalDate transactionDate;

                try {
                    transactionDate = LocalDate.parse(dateRaw);
                } catch (Exception e) {
                    throw new CsvFormatException("CSV format hatasi. Satir: " + lineNumber + " Tarih formati hatali. Beklenen format: yyyy-MM-dd");
                }
                String merchantName = merchantRaw;

                //csv den gelen tutar string gelir ama entityde bigdecimal , ceviri yapiyoruz
                BigDecimal amount;

                try {
                    amount = new BigDecimal(amountRaw);
                } catch (Exception e) {
                    throw new CsvFormatException("CSV format hatasi. Satir: " + lineNumber + " Tutar formati hatali.");
                }

                // dorduncu kolonu aciklama olarak aliyoruz
                String description = resolver.value(values, CsvColumnType.DESCRIPTION);

                //csv satirindan bir java esnesi olusturuyoruz
                TransactionRecord transactionRecord = new TransactionRecord(
                        transactionDate,
                        merchantName,
                        amount,
                        description
                );
                // az once olusturulan nesne simdi dbye kaydediliyor , save ile
                TransactionRecord savedTransaction =
                        transactionRecordRepository.save(transactionRecord);
                //

                TransactionRecordResponseDto responseDto = new TransactionRecordResponseDto(
                        savedTransaction.getId(),
                        savedTransaction.getTransactionDate(),
                        savedTransaction.getMerchantName(),
                        savedTransaction.getAmount(),
                        savedTransaction.getDescription()
                );
                savedTransactions.add(responseDto);
            }
            // eger yukaridaki islemlerden biri eksik ise hata at
        } catch (CsvFormatException e) {
            // Bizim attigimiz format hatasi: oldugu gibi yukari frlat, handler hallediyor.
            throw e;
        } catch (Exception e) {
            // Beklenmedik bir sey (dosya okunamadi, IOException vs). Yine CsvFormatException'a sar
            // cunku kullanici acisindan hala "import basarisiz oldu" durumu, ve mesaji kontrollu tutalim.
            throw new CsvFormatException("CSV dosyasi okunurken hata olustu: " + e.getMessage());
        }
        // methodun sonunda kaydedilen butun transaction kayitlarini donduruyoruz
        return savedTransactions;
    }
}
