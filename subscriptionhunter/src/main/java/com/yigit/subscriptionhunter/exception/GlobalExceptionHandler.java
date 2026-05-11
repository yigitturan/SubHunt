package com.yigit.subscriptionhunter.exception;

import com.yigit.subscriptionhunter.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.yigit.subscriptionhunter.exception.AppException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException exception) {

        Map<String, String> errors = new HashMap<>();

        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ErrorResponse errorResponse = new ErrorResponse(
                false,
                "Validation failed",
                errors
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // Bizim domain hatalarimiz: AppException ve butun alt siniflari.
    // Her exception kendi HTTP status'unu tasidigi icin handler tek bir yerden cevap uretir.
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleAppException(AppException exception) {

        ErrorResponse errorResponse = new ErrorResponse(
                false,
                exception.getMessage(),
                null
        );

        return new ResponseEntity<>(errorResponse, exception.getStatus());
    }

    // Beklenmedik herhangi bir RuntimeException buraya duser (NullPointer, DB hatasi, vs).
    // Bunlar bizim bug'lariniz demek -> 500 donelim, kullaniciyi yanlis yonlendirmeyelim.
    // Production'da burada ayrica log almak sart (ileride eklenecek).
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(RuntimeException exception) {

        ErrorResponse errorResponse = new ErrorResponse(
                false,
                "Beklenmedik bir hata olustu. Lutfen tekrar deneyin.",
                null
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}