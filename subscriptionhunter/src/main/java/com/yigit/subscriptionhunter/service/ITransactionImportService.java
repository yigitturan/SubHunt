package com.yigit.subscriptionhunter.service;

import com.yigit.subscriptionhunter.dto.TransactionRecordResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ITransactionImportService {

    // ben transaction import islemi yapacagim, bir dosya verilicek, bende icinden transaction kayitlarini
    // cikartip liste olarak donecegim.
    //                  MultipartFile, Spring’in dosya upload için kullandığı özel bir class’tır.
    //                  Yani kullanıcı Postman’dan veya frontend’den dosya gönderince
    //                  Spring bunu normal String veya JSON olarak değil, MultipartFile olarak yakalar.
    List<TransactionRecordResponseDto> importCsv(MultipartFile file);

}