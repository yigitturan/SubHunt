package com.yigit.subscriptionhunter.exception;

import org.springframework.http.HttpStatus;

// Tum kendi exception'larimizin atasi.
// abstract: kimse "yeni AppException()" yapamaz. Her exception bir alt sinif olmali,
// boylece "ne tur bir hata" sorusunu sinif adina sormak zorundayiz.
public abstract class AppException extends RuntimeException {

    // Her exception kendi HTTP status'unu bilir. Boylece handler tek bir yerden
    // hepsini idare edebilir, exception'a sormasi yeter.
    private final HttpStatus status;

    // protected: sadece alt siniflar bu constructor'i cagirabilir.
    // public yapsaydik "abstract" kuralini delip dolayli olarak instance uretilebilirdi.
    protected AppException(String message, HttpStatus status) {
        super(message); // mesaji ust sinifa (RuntimeException) gonder
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}