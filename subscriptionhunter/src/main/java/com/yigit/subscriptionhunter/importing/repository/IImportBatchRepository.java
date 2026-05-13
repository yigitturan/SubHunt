package com.yigit.subscriptionhunter.importing.repository;

import com.yigit.subscriptionhunter.importing.entity.ImportBatch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IImportBatchRepository extends JpaRepository<ImportBatch, Long> {
}
