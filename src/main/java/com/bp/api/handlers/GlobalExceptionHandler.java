package com.bp.api.handlers;

import java.net.SocketTimeoutException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeoutException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;

import com.bp.api.builders.ResponseBuilder;
import com.bp.api.exceptions.HttpException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LogManager.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({ SocketTimeoutException.class, TimeoutException.class })
    public ResponseEntity<Map<String, Object>> handleTimeout(Exception ex, HttpServletRequest request) {

        logger.error(ex);

        String method = request.getMethod();
        String path = request.getRequestURI();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(method)
                .setPath(path)
                .setStatus(HttpStatus.GATEWAY_TIMEOUT)
                .setErrors("Operation timed out")
                .getResponse());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        logger.error(ex);

        String method = request.getMethod();
        String path = request.getRequestURI();

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField().replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(method)
                .setPath(path)
                .setStatus(HttpStatus.BAD_REQUEST)
                .setErrors(errors)
                .getResponse());

    }

    @ExceptionHandler(UnrecognizedPropertyException.class)
    public ResponseEntity<Map<String, Object>> handleUnrecognizedPropertyException(
            UnrecognizedPropertyException ex, HttpServletRequest request) {
        logger.error(ex);
        String method = request.getMethod();
        String path = request.getRequestURI();
        String fieldName = ex.getPropertyName();
        String errorMessage = "Unknown field '" + fieldName + "' encountered in JSON.";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(method)
                .setPath(path)
                .setStatus(HttpStatus.BAD_REQUEST)
                .setErrors(errorMessage)
                .getResponse());

    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        logger.error(ex);
        String method = request.getMethod();
        String path = request.getRequestURI();
        // Invalid input format
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(method)
                .setPath(path)
                .setStatus(HttpStatus.BAD_REQUEST)
                .setErrors("Invalid input format. Please check your request body.")
                .getResponse());
    }

    @ExceptionHandler(SQLException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolationException(
            SQLException ex, HttpServletRequest request) {
        logger.error(ex);
        String method = request.getMethod();
        String path = request.getRequestURI();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(method)
                .setPath(path)
                .setStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                .setErrors(handleSqlException(ex))
                .getResponse());

    }

    private String handleSqlException(SQLException ex) {
        logger.error(ex);
        String sqlState = ex.getSQLState();
        switch (sqlState) {
            case "23000":
                if (ex.getMessage().contains("Duplicate entry")) {
                    return "It looks like you've already entered this information. Please check for duplicates and try again.";
                } else if (ex.getMessage().contains("foreign key constraint fails")) {
                    return "This entry relies on other related information that was not found or is incorrect. Please verify all linked data.";
                } else if (ex.getMessage().contains("CHECK constraint failed")) {
                    return "Some information didn't meet the required conditions. Please review and ensure all fields are valid.";
                } else {
                    return "There seems to be a conflict with existing data. Please check your input and try again.";
                }
            case "22001":
                return "One or more fields contain too much text. Please reduce the length of your entries and try again.";
            case "22007":
                return "The date format you entered is incorrect. Please use the format YYYY-MM-DD.";
            case "22003":
                return "A number you entered is too large or too small. Please verify the values and try again.";
            case "23502":
                return "A required field is missing. Please ensure all required information is provided.";
            case "23505":
                return "This information already exists in the system. Please avoid duplicate entries.";
            case "22012":
                return "There was an attempt to divide by zero, which is not allowed. Please check any calculations or values.";
            case "HY000":
                return "An unexpected database error occurred. Please check your entries or try again later.";
            default:
                return String.format(
                        "An unexpected error occurred: %s (SQL State: %s). Please contact support if the issue persists.",
                        ex.getMessage(), sqlState);
        }
    }

    @ExceptionHandler(HttpException.class)
    public ResponseEntity<Map<String, Object>> handleHttpException(
            HttpException ex, HttpServletRequest request) {

        logger.error(ex);
        String method = request.getMethod();
        String path = request.getRequestURI();

        ResponseBuilder responseBuilder = new ResponseBuilder()
                .setTimestamp()
                .setMethod(method)
                .setPath(path)
                .setStatus(ex.getStatus())

                .setResponseCode(ex.getResponseCode())
                .setResponseDesc(ex.getResponseDesc());

        if (ex.getResponseDesc() == null) {
            responseBuilder.setErrors(
                    ex.getMessage() != null ? ex.getMessage() : "Something went wrong, please try again later.");
        }

        return ResponseEntity.status(ex.getStatus()).body(responseBuilder.getResponse());

    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        logger.error(ex);
        String method = request.getMethod();
        String path = request.getRequestURI();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(method)
                .setPath(path)
                .setStatus(HttpStatus.NOT_FOUND)
                .setErrors(ex.getMessage())
                .getResponse());
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<Map<String, Object>> noHandlerFoundException(
            NoHandlerFoundException ex, HttpServletRequest request) {
        logger.error(ex);
        String method = request.getMethod();
        String path = request.getRequestURI();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(method)
                .setPath(path)
                .setStatus(HttpStatus.NOT_FOUND)
                .setErrors("Not found")
                .getResponse());

    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(
            Exception ex, HttpServletRequest request) {
        logger.error(ex);
        String method = request.getMethod();
        String path = request.getRequestURI();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(method)
                .setPath(path)
                .setStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                .setErrors(ex.getMessage() != null ? ex.getMessage() : "Something went wrong, please try again later.")
                .getResponse());

    }
}