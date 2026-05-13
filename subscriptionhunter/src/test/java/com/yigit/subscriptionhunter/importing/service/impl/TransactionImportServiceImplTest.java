package com.yigit.subscriptionhunter.importing.service.impl;

import com.yigit.subscriptionhunter.importing.dto.CsvImportResponseDto;
import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.merchant.service.MerchantNormalizer;
import com.yigit.subscriptionhunter.repository.ITransactionRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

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
    private MerchantNormalizer merchantNormalizer;

    @InjectMocks
    private TransactionImportServiceImpl transactionImportService;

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
                csv.getBytes()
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
                csv.getBytes()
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
                csv.getBytes()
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
}
