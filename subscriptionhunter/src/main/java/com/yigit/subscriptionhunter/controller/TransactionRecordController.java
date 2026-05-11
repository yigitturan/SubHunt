package com.yigit.subscriptionhunter.controller;

import com.yigit.subscriptionhunter.dto.TransactionRecordRequestDto;
import com.yigit.subscriptionhunter.dto.TransactionRecordResponseDto;
import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.service.ITransactionImportService;
import com.yigit.subscriptionhunter.service.ITransactionRecordService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController // bu class in restAPI controller oldugunu soyluyor ( yani HTTP request alabilir)
@RequestMapping("/api/transactions") // base url - /api/transactions endpointi olustu
public class TransactionRecordController {

    // constructor injection
    // service i controller 'a bagliyoruz
    // controller db ye direk gitmiyor
    private final ITransactionRecordService transactionRecordService;

    //yeni service i enjekte ettik
    private final ITransactionImportService transactionImportService;


    public TransactionRecordController(
            ITransactionRecordService transactionRecordService,
            ITransactionImportService transactionImportService
    ) {
        this.transactionRecordService = transactionRecordService;
        this.transactionImportService = transactionImportService;
    }


    // HTTP post request yakalar
    @PostMapping
    public TransactionRecordResponseDto saveTransaction(@Valid @RequestBody TransactionRecordRequestDto transactionRecordDto) {
        return transactionRecordService.saveTransaction(transactionRecordDto);
    }

    // !! gelen jsonu java objesine cevirir
    // Gelen Jsonu { ..amount:59.90...} spring otomatik TransactionRecord objesine donusturur
    @GetMapping
    public List<TransactionRecordResponseDto> getAllTransactions() {

        return transactionRecordService.getAllTransactions();
    }

    //csv den okunan ve db ye kaydedilen transaction kayitlarinin listesini response olarak geri vericek
    @PostMapping("/upload/csv") //bu method post istegi yakalayacak
    public List<TransactionRecord> uploadCsv(@RequestParam("file") MultipartFile file) {
        return transactionImportService.importCsv(file);
    }

}
