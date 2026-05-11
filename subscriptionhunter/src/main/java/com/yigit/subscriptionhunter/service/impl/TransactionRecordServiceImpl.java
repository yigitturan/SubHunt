package com.yigit.subscriptionhunter.service.impl;

import com.yigit.subscriptionhunter.dto.TransactionRecordRequestDto;
import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.repository.ITransactionRecordRepository;
import com.yigit.subscriptionhunter.service.ITransactionRecordService;
import org.springframework.stereotype.Service;
import com.yigit.subscriptionhunter.dto.TransactionRecordResponseDto;
import java.util.ArrayList;

import java.util.List;

@Service //bu class business logic katmani
public class TransactionRecordServiceImpl implements ITransactionRecordService {

    // constructor injection
    // bu degisken sayesinde service database e ulasabiliyor
    private final ITransactionRecordRepository transactionRecordRepository;

    //spring bu service classini olustururken icine repository yi otomatik verecek
    // buna dependecy injection deniyor
    public TransactionRecordServiceImpl(ITransactionRecordRepository transactionRecordRepository) {
        this.transactionRecordRepository = transactionRecordRepository;
    }

    // kullanicidan bir islem geldi diyelim, service bunu aliyor ve sunu cagiriyor
    //buda  data base e insert gibi bir sql atiyor ve datalar database e gidiyor
    @Override
    public TransactionRecordResponseDto saveTransaction(TransactionRecordRequestDto transactionRecordRequestDto) {

        TransactionRecord transactionRecord = new TransactionRecord(
                transactionRecordRequestDto.getTransactionDate(),
                transactionRecordRequestDto.getMerchantName(),
                transactionRecordRequestDto.getAmount(),
                transactionRecordRequestDto.getDescription()
        );

        TransactionRecord savedTransaction = transactionRecordRepository.save(transactionRecord);

        return new TransactionRecordResponseDto(
                savedTransaction.getId(),
                savedTransaction.getTransactionDate(),
                savedTransaction.getMerchantName(),
                savedTransaction.getAmount(),
                savedTransaction.getDescription()
        );
    }

    // bu methodda databasedeki butun kayitlari getirir yani select gibi sql atar
    // sonuc olarak java tarafina liste doner , yani birdenn fazla islem kayidi
    // yeni: entityi dbye kaydettikten sonra response dto ya cevirmek
    @Override
    public List<TransactionRecordResponseDto> getAllTransactions() {

        List<TransactionRecord> transactionRecords = transactionRecordRepository.findAll();
        List<TransactionRecordResponseDto> responseDtos = new ArrayList<>();

        for (TransactionRecord transactionRecord : transactionRecords) {
            TransactionRecordResponseDto responseDto = new TransactionRecordResponseDto(
                    transactionRecord.getId(),
                    transactionRecord.getTransactionDate(),
                    transactionRecord.getMerchantName(),
                    transactionRecord.getAmount(),
                    transactionRecord.getDescription()
            );

            responseDtos.add(responseDto);
        }

        return responseDtos;
    }
}