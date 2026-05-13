package com.yigit.subscriptionhunter.service.impl;

import com.yigit.subscriptionhunter.dto.TransactionRecordRequestDto;
import com.yigit.subscriptionhunter.dto.TransactionRecordResponseDto;
import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.merchant.service.MerchantNormalizer;
import com.yigit.subscriptionhunter.repository.ITransactionRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionRecordServiceImplTest {

    @Mock
    private ITransactionRecordRepository transactionRecordRepository;

    @Mock
    private MerchantNormalizer merchantNormalizer;

    @InjectMocks
    private TransactionRecordServiceImpl transactionRecordService;

    @Test
    void saveTransaction_rawMerchantAdiniSaklarVeNormalizeMerchantAdiniDoner() {
        // Arrange
        TransactionRecordRequestDto requestDto = new TransactionRecordRequestDto(
                LocalDate.of(2026, 5, 13),
                "PAYPAL *NETFLIX",
                new BigDecimal("149.99"),
                "monthly subscription"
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
        TransactionRecordResponseDto response = transactionRecordService.saveTransaction(requestDto);

        // Assert
        assertEquals("Netflix", response.getMerchantName());
        assertEquals("PAYPAL *NETFLIX", response.getRawMerchantName());
    }
}
