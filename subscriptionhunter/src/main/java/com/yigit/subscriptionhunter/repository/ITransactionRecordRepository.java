package com.yigit.subscriptionhunter.repository;

import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/*
Bu ne işe yarıyor?
Bu interface sayesinde Spring bize otomatik olarak şunları veriyor:
save()
findAll()
findById()
deleteById()
Yani biz SQL yazmadan TransactionRecord kayıtlarını database’e kaydedebileceğiz.
 */
public interface ITransactionRecordRepository extends JpaRepository<TransactionRecord, Long> {
    boolean existsByTransactionDateAndMerchantNameAndAmountAndTransactionType(
            LocalDate transactionDate,
            String merchantName,
            BigDecimal amount,
            TransactionType transactionType
    );

    List<TransactionRecord> findByTransactionTypeOrderByMerchantNameAscTransactionDateAsc(TransactionType transactionType);
}
