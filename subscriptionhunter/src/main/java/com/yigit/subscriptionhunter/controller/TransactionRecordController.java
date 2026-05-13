package com.yigit.subscriptionhunter.controller;

import com.yigit.subscriptionhunter.importing.dto.CsvImportResponseDto;
import com.yigit.subscriptionhunter.dto.TransactionRecordRequestDto;
import com.yigit.subscriptionhunter.dto.TransactionRecordResponseDto;
import com.yigit.subscriptionhunter.importing.service.ITransactionImportService;
import com.yigit.subscriptionhunter.service.ITransactionRecordService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionRecordController {

    private final ITransactionRecordService transactionRecordService;
    private final ITransactionImportService transactionImportService;

    public TransactionRecordController(
            ITransactionRecordService transactionRecordService,
            ITransactionImportService transactionImportService
    ) {
        this.transactionRecordService = transactionRecordService;
        this.transactionImportService = transactionImportService;
    }

    @PostMapping
    public TransactionRecordResponseDto saveTransaction(@Valid @RequestBody TransactionRecordRequestDto transactionRecordDto) {
        return transactionRecordService.saveTransaction(transactionRecordDto);
    }

    @GetMapping
    public List<TransactionRecordResponseDto> getAllTransactions() {
        return transactionRecordService.getAllTransactions();
    }

    @PostMapping("/upload/csv")
    public CsvImportResponseDto uploadCsv(@RequestParam("file") MultipartFile file) {
        return transactionImportService.importCsv(file);
    }
}
