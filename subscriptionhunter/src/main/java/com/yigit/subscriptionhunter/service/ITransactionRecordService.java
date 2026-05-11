package com.yigit.subscriptionhunter.service;

import com.yigit.subscriptionhunter.entity.TransactionRecord;

import java.util.List;

public interface ITransactionRecordService {

    //Database e kayit aticak
    TransactionRecord saveTransaction(TransactionRecord transactionRecord);

    // tum transactionlari getiricek
    List<TransactionRecord> getAllTransactions();

}