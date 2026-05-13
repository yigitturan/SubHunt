package com.yigit.subscriptionhunter.importing.dto;
// bu dosya tek bir basarisiz cvs satirini temsil ediyor
public class CsvImportFailedLineDto {
    private int lineNumber;
    private String reason;

    public CsvImportFailedLineDto() {
    }

    public CsvImportFailedLineDto(int lineNumber, String reason) {
        this.lineNumber = lineNumber;
        this.reason = reason;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
