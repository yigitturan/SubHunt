package com.yigit.subscriptionhunter.exception;

import org.springframework.http.HttpStatus;

public class DuplicateTransactionException extends AppException {

    public DuplicateTransactionException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
