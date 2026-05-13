package com.yigit.subscriptionhunter.importing.dto;

import com.yigit.subscriptionhunter.dto.TransactionRecordResponseDto;

import java.util.List;

// bu dosya import isleminin genel sonucunu temsil edecek
public class CsvImportResponseDto {

    private Long importId;
    private List<TransactionRecordResponseDto> savedTransactions;
    private List<CsvImportFailedLineDto> failedLines;

    public CsvImportResponseDto() {
    }

    public CsvImportResponseDto(
            List<TransactionRecordResponseDto> savedTransactions,
            List<CsvImportFailedLineDto> failedLines
    ) {
        this.savedTransactions = savedTransactions;
        this.failedLines = failedLines;
    }

    public CsvImportResponseDto(
            Long importId,
            List<TransactionRecordResponseDto> savedTransactions,
            List<CsvImportFailedLineDto> failedLines
    ) {
        this.importId = importId;
        this.savedTransactions = savedTransactions;
        this.failedLines = failedLines;
    }

    public Long getImportId() {
        return importId;
    }

    public void setImportId(Long importId) {
        this.importId = importId;
    }

    public List<TransactionRecordResponseDto> getSavedTransactions() {
        return savedTransactions;
    }

    public void setSavedTransactions(List<TransactionRecordResponseDto> savedTransactions) {
        this.savedTransactions = savedTransactions;
    }

    public List<CsvImportFailedLineDto> getFailedLines() {
        return failedLines;
    }

    public void setFailedLines(List<CsvImportFailedLineDto> failedLines) {
        this.failedLines = failedLines;
    }
}
