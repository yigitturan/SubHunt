package com.yigit.subscriptionhunter.service.impl;

import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.repository.ITransactionRecordRepository;
import com.yigit.subscriptionhunter.service.ITransactionRecordService;
import org.springframework.stereotype.Service;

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
    public TransactionRecord saveTransaction(TransactionRecord transactionRecord) {
        return transactionRecordRepository.save(transactionRecord);
    }

    // bu methodda databasedeki butun kayitlari getirir yani select gibi sql atar
    // sonuc olarak java tarafina liste doner , yani birdenn fazla islem kayidi
    @Override
    public List<TransactionRecord> getAllTransactions() {
        return transactionRecordRepository.findAll();
    }
}