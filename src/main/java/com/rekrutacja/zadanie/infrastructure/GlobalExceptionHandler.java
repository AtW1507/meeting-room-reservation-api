package com.rekrutacja.zadanie.infrastructure;

import com.rekrutacja.zadanie.domain.reservations.InvalidReservationDateException;
import com.rekrutacja.zadanie.domain.reservations.InvalidReservationStatusException;
import com.rekrutacja.zadanie.domain.reservations.ReservationNotFoundException;
import com.rekrutacja.zadanie.domain.reservations.ReservationTimeConflictException;
import com.rekrutacja.zadanie.infrastructure.dto.ErrorResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ReservationNotFoundException.class)
    ResponseEntity<ErrorResponseDto> handleReservationNotFound(
            ReservationNotFoundException exception
    ) {
        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                "Reservation with id " + exception.getMessage() + " not found"
        );
    }

    @ExceptionHandler(ReservationTimeConflictException.class)
    ResponseEntity<ErrorResponseDto> handleReservationTimeConflict(
            ReservationTimeConflictException exception
    ) {
        return buildErrorResponse(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }

    @ExceptionHandler(InvalidReservationStatusException.class)
    ResponseEntity<ErrorResponseDto> handleInvalidReservationStatus(
            InvalidReservationStatusException exception
    ) {
        return buildErrorResponse(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }

    @ExceptionHandler(InvalidReservationDateException.class)
    ResponseEntity<ErrorResponseDto> handleInvalidReservationDate(
            InvalidReservationDateException exception
    ) {
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponseDto> handleValidationException(
            MethodArgumentNotValidException exception
    ) {
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return buildErrorResponse(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseEntity<ErrorResponseDto> buildErrorResponse(
            HttpStatus status,
            String message
    ) {
        ErrorResponseDto response = new ErrorResponseDto(
                status.value(),
                message,
                Instant.now()
        );

        return ResponseEntity.status(status).body(response);
    }
}