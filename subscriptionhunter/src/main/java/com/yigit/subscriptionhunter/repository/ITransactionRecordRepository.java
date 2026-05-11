package com.yigit.subscriptionhunter.repository;

import com.yigit.subscriptionhunter.entity.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
