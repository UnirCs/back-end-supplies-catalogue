package com.unir.supplies.orders.controller;

import com.unir.supplies.orders.controller.model.ErrorResponse;
import com.unir.supplies.orders.exception.InsufficientStockException;
import com.unir.supplies.orders.exception.SupplyNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class SuppliesControllerAdvice {

    @ExceptionHandler(SupplyNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleSupplyNotFound(SupplyNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientStock(InsufficientStockException ex) {
        return error(HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        return error(HttpStatus.BAD_REQUEST, ex);
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, RuntimeException ex) {
        return ResponseEntity.status(status).body(ErrorResponse.builder().details(ex.getMessage()).build());
    }
}
