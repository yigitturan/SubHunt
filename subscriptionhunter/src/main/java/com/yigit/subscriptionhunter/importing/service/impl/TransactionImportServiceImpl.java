package com.yigit.subscriptionhunter.importing.service.impl;

import com.yigit.subscriptionhunter.dto.TransactionRecordResponseDto;
import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.entity.TransactionType;
import com.yigit.subscriptionhunter.exception.CsvFormatException;
import com.yigit.subscriptionhunter.importing.csv.CsvColumnType;
import com.yigit.subscriptionhunter.importing.csv.CsvHeaderResolver;
import com.yigit.subscriptionhunter.importing.dto.CsvImportFailedLineDto;
import com.yigit.subscriptionhunter.importing.dto.CsvImportResponseDto;
import com.yigit.subscriptionhunter.importing.entity.ImportBatch;
import com.yigit.subscriptionhunter.importing.parser.CurrencyParser;
import com.yigit.subscriptionhunter.importing.parser.FlexibleDateParser;
import com.yigit.subscriptionhunter.importing.parser.MoneyAmountParser;
import com.yigit.subscriptionhunter.importing.parser.TransactionTypeParser;
import com.yigit.subscriptionhunter.importing.repository.IImportBatchRepository;
import com.yigit.subscriptionhunter.importing.service.ITransactionImportService;
import com.yigit.subscriptionhunter.merchant.service.MerchantNormalizer;
import com.yigit.subscriptionhunter.repository.ITransactionRecordRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class TransactionImportServiceImpl implements ITransactionImportService {

    private final ITransactionRecordRepository transactionRecordRepository;
    private final IImportBatchRepository importBatchRepository;
    private final MerchantNormalizer merchantNormalizer;
    private final FlexibleDateParser flexibleDateParser = new FlexibleDateParser();
    private final MoneyAmountParser moneyAmountParser = new MoneyAmountParser();
    private final CurrencyParser currencyParser = new CurrencyParser();
    private final TransactionTypeParser transactionTypeParser = new TransactionTypeParser();

    public TransactionImportServiceImpl(
            ITransactionRecordRepository transactionRecordRepository,
            IImportBatchRepository importBatchRepository,
            MerchantNormalizer merchantNormalizer
    ) {
        this.transactionRecordRepository = transactionRecordRepository;
        this.importBatchRepository = importBatchRepository;
        this.merchantNormalizer = merchantNormalizer;
    }

    @Override
    public CsvImportResponseDto importCsv(MultipartFile file) {
        List<TransactionRecordResponseDto> savedTransactions = new ArrayList<>();
        List<CsvImportFailedLineDto> failedLines = new ArrayList<>();
        ImportBatch importBatch = importBatchRepository.save(new ImportBatch(file.getOriginalFilename()));

        try (
                Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
                CSVParser csvParser = CSVFormat.DEFAULT.builder()
                        .setTrim(true)
                        .setIgnoreEmptyLines(true)
                        .get()
                        .parse(reader)
        ) {
            Iterator<CSVRecord> csvRecords = csvParser.iterator();

            if (!csvRecords.hasNext()) {
                throw new CsvFormatException("CSV header satiri bos olamaz");
            }

            CsvHeaderResolver resolver = new CsvHeaderResolver(toArray(csvRecords.next()));

            while (csvRecords.hasNext()) {
                CSVRecord csvRecord = csvRecords.next();
                int lineNumber = (int) csvRecord.getRecordNumber();
                String[] values = toArray(csvRecord);

                String dateRaw = resolver.value(values, CsvColumnType.DATE);
                String merchantRaw = resolver.value(values, CsvColumnType.MERCHANT);
                String amountRaw = resolver.value(values, CsvColumnType.AMOUNT);
                String currencyRaw = resolver.value(values, CsvColumnType.CURRENCY);
                String transactionTypeRaw = resolver.value(values, CsvColumnType.TRANSACTION_TYPE);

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
                    transactionDate = flexibleDateParser.parse(dateRaw);
                } catch (Exception e) {
                    failedLines.add(new CsvImportFailedLineDto(lineNumber, "Tarih formati hatali. Desteklenen formatlar: yyyy-MM-dd, dd/MM/yyyy, dd.MM.yyyy, MM/dd/yyyy"));
                    continue;
                }

                String rawMerchantName = merchantRaw;
                String merchantName = merchantNormalizer.normalize(rawMerchantName);

                BigDecimal amount;

                try {
                    amount = moneyAmountParser.parse(amountRaw);
                } catch (Exception e) {
                    failedLines.add(new CsvImportFailedLineDto(lineNumber, "Tutar formati hatali."));
                    continue;
                }

                String currency = currencyParser.parse(currencyRaw, amountRaw);
                TransactionType transactionType = transactionTypeParser.parse(transactionTypeRaw, amountRaw);

                String description = resolver.value(values, CsvColumnType.DESCRIPTION);

                TransactionRecord transactionRecord = new TransactionRecord(
                        transactionDate,
                        merchantName,
                        amount,
                        description
                );
                // Bankadan gelen orijinal merchant adini sakliyoruz.
                transactionRecord.setRawMerchantName(rawMerchantName);
                transactionRecord.setAmount(amount.abs());
                transactionRecord.setCurrency(currency);
                transactionRecord.setTransactionType(transactionType);
                transactionRecord.setImportId(importBatch.getId());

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

                TransactionRecord savedTransaction = transactionRecordRepository.save(transactionRecord);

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

            importBatch.setSavedCount(savedTransactions.size());
            importBatch.setFailedCount(failedLines.size());
            importBatchRepository.save(importBatch);
        } catch (CsvFormatException e) {
            throw e;
        } catch (Exception e) {
            throw new CsvFormatException("CSV dosyasi okunurken hata olustu: " + e.getMessage());
        }

        return new CsvImportResponseDto(importBatch.getId(), savedTransactions, failedLines);
    }

    private String[] toArray(CSVRecord csvRecord) {
        String[] values = new String[csvRecord.size()];

        for (int i = 0; i < csvRecord.size(); i++) {
            values[i] = csvRecord.get(i);
        }

        return values;
    }
}
