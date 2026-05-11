package com.yigit.subscriptionhunter.service;

import com.yigit.subscriptionhunter.dto.TransactionRecordRequestDto;
import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.dto.TransactionRecordResponseDto;

import java.util.List;

public interface ITransactionRecordService {

    //Database e kayit aticak
    TransactionRecordResponseDto saveTransaction(TransactionRecordRequestDto transactionRecordRequestDto);

    // tum transactionlari getiricek
    List<TransactionRecordResponseDto> getAllTransactions();

}