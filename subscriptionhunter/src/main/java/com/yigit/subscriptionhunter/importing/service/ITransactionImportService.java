package com.yigit.subscriptionhunter.importing.service;

import com.yigit.subscriptionhunter.importing.dto.CsvImportResponseDto;
import org.springframework.web.multipart.MultipartFile;

public interface ITransactionImportService {

    CsvImportResponseDto importCsv(MultipartFile file);

}
