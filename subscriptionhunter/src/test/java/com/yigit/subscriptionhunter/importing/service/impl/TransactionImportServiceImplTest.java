package com.yigit.subscriptionhunter.importing.service.impl;

import com.yigit.subscriptionhunter.entity.TransactionType;
import com.yigit.subscriptionhunter.importing.dto.CsvImportResponseDto;
import com.yigit.subscriptionhunter.importing.entity.ImportBatch;
import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.importing.repository.IImportBatchRepository;
import com.yigit.subscriptionhunter.merchant.service.MerchantNormalizer;
import com.yigit.subscriptionhunter.repository.ITransactionRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionImportServiceImplTest {

    @Mock
    private ITransactionRecordRepository transactionRecordRepository;

    @Mock
    private IImportBatchRepository importBatchRepository;

    @Mock
    private MerchantNormalizer merchantNormalizer;

    @InjectMocks
    private TransactionImportServiceImpl transactionImportService;

    @BeforeEach
    void setUp() {
        when(importBatchRepository.save(any(ImportBatch.class)))
                .thenAnswer(invocation -> {
                    ImportBatch importBatch = invocation.getArgument(0);
                    importBatch.setId(99L);
                    return importBatch;
                });
    }

    @Test
    void importCsv_validVeHataliSatiriAyriListelerdeDondurur() {
        // Arrange
        String csv = "date,merchant,amount,description\n"
                + "2026-05-13,Netflix,149.99,monthly subscription\n"
                + "2026-05-14,Spotify,,missing amount\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "transactions.csv",
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );

        when(transactionRecordRepository.existsByTransactionDateAndMerchantNameAndAmountAndTransactionType(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(false);

        when(merchantNormalizer.normalize(any())).thenAnswer(invocation -> invocation.getArgument(0));

        when(transactionRecordRepository.save(any(TransactionRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CsvImportResponseDto response = transactionImportService.importCsv(file);

        // Assert
        assertEquals(1, response.getSavedTransactions().size());
        assertEquals(99L, response.getImportId());
        assertEquals(1, response.getFailedLines().size());
        assertEquals(3, response.getFailedLines().get(0).getLineNumber());
        assertEquals("Tutar bos olamaz.", response.getFailedLines().get(0).getReason());

        verify(transactionRecordRepository, times(1)).save(any(TransactionRecord.class));
    }

    @Test
    void importCsv_duplicateSatiriFailedLinesIcineEklerVeKaydetmez() {
        // Arrange
        String csv = "date,merchant,amount,description\n"
                + "2026-05-13,Netflix,149.99,monthly subscription\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "transactions.csv",
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );

        when(transactionRecordRepository.existsByTransactionDateAndMerchantNameAndAmountAndTransactionType(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(true);

        when(merchantNormalizer.normalize(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CsvImportResponseDto response = transactionImportService.importCsv(file);

        // Assert
        assertEquals(0, response.getSavedTransactions().size());
        assertEquals(1, response.getFailedLines().size());
        assertEquals(2, response.getFailedLines().get(0).getLineNumber());
        assertEquals("Duplicate transaction bulundu.", response.getFailedLines().get(0).getReason());

        verify(transactionRecordRepository, never()).save(any(TransactionRecord.class));
    }

    @Test
    void importCsv_rawMerchantAdiniSaklarVeNormalizeMerchantAdiniDoner() {
        // Arrange
        String csv = "date,merchant,amount,description\n"
                + "2026-05-13,PAYPAL *NETFLIX,149.99,monthly subscription\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "transactions.csv",
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );

        when(merchantNormalizer.normalize("PAYPAL *NETFLIX")).thenReturn("Netflix");

        when(transactionRecordRepository.existsByTransactionDateAndMerchantNameAndAmountAndTransactionType(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(false);

        when(transactionRecordRepository.save(any(TransactionRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CsvImportResponseDto response = transactionImportService.importCsv(file);

        // Assert
        assertEquals(1, response.getSavedTransactions().size());
        assertEquals("Netflix", response.getSavedTransactions().get(0).getMerchantName());
        assertEquals("PAYPAL *NETFLIX", response.getSavedTransactions().get(0).getRawMerchantName());

        verify(transactionRecordRepository, times(1)).save(any(TransactionRecord.class));
    }

    @Test
    void importCsv_tirnakIcindeVirgulOlanMerchantAdiniDogruOkur() {
        // Arrange
        String csv = "date,merchant,amount,description\n"
                + "2026-05-13,\"Netflix, Inc.\",149.99,\"monthly subscription\"\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "transactions.csv",
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );

        when(merchantNormalizer.normalize("Netflix, Inc.")).thenReturn("Netflix");

        when(transactionRecordRepository.existsByTransactionDateAndMerchantNameAndAmountAndTransactionType(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(false);

        when(transactionRecordRepository.save(any(TransactionRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CsvImportResponseDto response = transactionImportService.importCsv(file);

        // Assert
        assertEquals(1, response.getSavedTransactions().size());
        assertEquals("Netflix", response.getSavedTransactions().get(0).getMerchantName());
        assertEquals("Netflix, Inc.", response.getSavedTransactions().get(0).getRawMerchantName());
    }

    @Test
    void importCsv_bomTarihVeVirgulluTutarFormatlariniDestekler() {
        // Arrange
        String csv = "\uFEFFdate,merchant,amount,description\n"
                + "13/05/2026,Spotify,\"₺149,99\",music\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "transactions.csv",
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );

        when(merchantNormalizer.normalize("Spotify")).thenReturn("Spotify");

        when(transactionRecordRepository.existsByTransactionDateAndMerchantNameAndAmountAndTransactionType(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(false);

        when(transactionRecordRepository.save(any(TransactionRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CsvImportResponseDto response = transactionImportService.importCsv(file);

        // Assert
        assertEquals(1, response.getSavedTransactions().size());
        assertEquals(LocalDate.of(2026, 5, 13), response.getSavedTransactions().get(0).getTransactionDate());
        assertEquals(new BigDecimal("149.99"), response.getSavedTransactions().get(0).getAmount());
    }

    @Test
    void importCsv_currencyTypeVeImportIdAlanlariniDoldurur() {
        // Arrange
        String csv = "date,merchant,amount,currency,type,description\n"
                + "2026-05-13,Netflix,-149.99,USD,debit,monthly subscription\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "transactions.csv",
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );

        when(merchantNormalizer.normalize("Netflix")).thenReturn("Netflix");

        when(transactionRecordRepository.existsByTransactionDateAndMerchantNameAndAmountAndTransactionType(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(false);

        when(transactionRecordRepository.save(any(TransactionRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CsvImportResponseDto response = transactionImportService.importCsv(file);

        // Assert
        ArgumentCaptor<TransactionRecord> captor = ArgumentCaptor.forClass(TransactionRecord.class);
        verify(transactionRecordRepository).save(captor.capture());

        TransactionRecord savedRecord = captor.getValue();
        assertEquals(new BigDecimal("149.99"), savedRecord.getAmount());
        assertEquals("USD", savedRecord.getCurrency());
        assertEquals(TransactionType.DEBIT, savedRecord.getTransactionType());
        assertEquals(99L, savedRecord.getImportId());
        assertEquals(99L, response.getSavedTransactions().get(0).getImportId());
    }
}
