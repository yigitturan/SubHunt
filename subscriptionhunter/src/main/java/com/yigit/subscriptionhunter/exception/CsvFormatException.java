package com.yigit.subscriptionhunter.exception;

import org.springframework.http.HttpStatus;

// CSV parse / validation hatalarinin somut tipi.
// Status 400: kullanici kotu veri gonderdi, bizim hatamiz degil.
public class CsvFormatException extends AppException {

    public CsvFormatException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}