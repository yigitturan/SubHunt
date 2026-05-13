package com.yigit.subscriptionhunter.importing.service.impl;

import com.yigit.subscriptionhunter.importing.dto.CsvImportResponseDto;
import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.repository.ITransactionRecordRepository;
import com.yigit.subscriptionhunter.importing.service.ITransactionImportService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.yigit.subscriptionhunter.importing.dto.CsvImportFailedLineDto;


import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.yigit.subscriptionhunter.dto.TransactionRecordResponseDto;

import com.yigit.subscriptionhunter.importing.csv.CsvColumnType;
import com.yigit.subscriptionhunter.importing.csv.CsvHeaderResolver;

import com.yigit.subscriptionhunter.exception.CsvFormatException;

import com.yigit.subscriptionhunter.merchant.service.MerchantNormalizer;



@Service
public class TransactionImportServiceImpl implements ITransactionImportService {

    // service class i db ye direk sql yazarak gitmiyor, repository uzerinden gidiyor
    private final ITransactionRecordRepository transactionRecordRepository;

    private final MerchantNormalizer merchantNormalizer;


    public TransactionImportServiceImpl(
            ITransactionRecordRepository transactionRecordRepository,
            MerchantNormalizer merchantNormalizer
    ) {
        this.transactionRecordRepository = transactionRecordRepository;
        this.merchantNormalizer = merchantNormalizer;
    }



    //Kullanıcının yüklediği CSV dosyasını al → satır satır oku →
    // her satırı TransactionRecord nesnesine çevir → database’e kaydet → kaydedilenleri liste olarak geri döndür.
    @Override
    public CsvImportResponseDto importCsv(MultipartFile file) {

        //Burada boş bir liste oluşturuyoruz. - cvs icinden birden fazla islem olabilir (netflix,spotify..)
        List<TransactionRecordResponseDto> savedTransactions = new ArrayList<>();

        List<CsvImportFailedLineDto> failedLines = new ArrayList<>();


        try {
            //cvs dosyasini oku
            BufferedReader reader = new BufferedReader( // dosyayi satir satir okumamizi saglar
                    new InputStreamReader(file.getInputStream()) // icerigi akisa cagir
            );

            String line; // okunan her satiri gecici olarak tutan degisken
            CsvHeaderResolver resolver = null;
            int lineNumber = 0; // cvs de kacinci satirda oldugumuzu takip etmek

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
                    failedLines.add(new CsvImportFailedLineDto(lineNumber, "Islem tarihi bos olamaz."));
                    continue;
                }
                if (merchantRaw.isBlank()) {
                    failedLines.add(new CsvImportFailedLineDto(lineNumber, "Merchant name bos olamaz."));
                    continue;
                }
                if (amountRaw.isBlank()) {
                    failedLines.add(new CsvImportFailedLineDto(lineNumber, "Tutar bos olamaz."));
                    continue;
                }

                LocalDate transactionDate;

                try {
                    transactionDate = LocalDate.parse(dateRaw);
                } catch (Exception e) {
                    failedLines.add(new CsvImportFailedLineDto(lineNumber, "Tarih formati hatali. Beklenen format: yyyy-MM-dd"));
                    continue;
                }

                String rawMerchantName = merchantRaw;
                String merchantName = merchantNormalizer.normalize(rawMerchantName);


                //csv den gelen tutar string gelir ama entityde bigdecimal , ceviri yapiyoruz
                BigDecimal amount;

                try {
                    amount = new BigDecimal(amountRaw);
                } catch (Exception e) {
                    failedLines.add(new CsvImportFailedLineDto(lineNumber, "Tutar formati hatali."));
                    continue;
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

                // Bankadan gelen orijinal merchant adini sakliyoruz.
                transactionRecord.setRawMerchantName(rawMerchantName);

                boolean duplicateExists = transactionRecordRepository.existsByTransactionDateAndMerchantNameAndAmountAndTransactionType(
                        transactionRecord.getTransactionDate(),
                        transactionRecord.getMerchantName(),
                        transactionRecord.getAmount(),
                        transactionRecord.getTransactionType()
                );

                if (duplicateExists) {
                    failedLines.add(new CsvImportFailedLineDto(lineNumber, "Duplicate transaction bulundu."));
                    continue;
                }


                // az once olusturulan nesne simdi dbye kaydediliyor , save ile
                TransactionRecord savedTransaction =
                        transactionRecordRepository.save(transactionRecord);
                //

                TransactionRecordResponseDto responseDto = new TransactionRecordResponseDto(
                        savedTransaction.getId(),
                        savedTransaction.getTransactionDate(),
                        savedTransaction.getMerchantName(),
                        savedTransaction.getRawMerchantName(),
                        savedTransaction.getAmount(),
                        savedTransaction.getDescription(),
                        savedTransaction.getUserId(),
                        savedTransaction.getCurrency(),
                        savedTransaction.getTransactionType(),
                        savedTransaction.getImportId()
                );
                savedTransactions.add(responseDto);
            }
            // eger yukaridaki islemlerden biri eksik ise hata at
        } catch (CsvFormatException e) {
            // Bizim attigimiz format hatasi: oldugu gibi yukari firlat, handler hallediyor.
            throw e;
        } catch (Exception e) {
            // Beklenmedik bir sey (dosya okunamadi, IOException vs). Yine CsvFormatException'a sar
            // cunku kullanici acisindan hala "import basarisiz oldu" durumu, ve mesaji kontrollu tutalim.
            throw new CsvFormatException("CSV dosyasi okunurken hata olustu: " + e.getMessage());
        }
        // methodun sonunda kaydedilen butun transaction kayitlarini donduruyoruz
        return new CsvImportResponseDto(savedTransactions, failedLines);


    }
}
