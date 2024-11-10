package com.pinpype.batman.dto.validators;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;


public class DateFormatValidator implements ConstraintValidator<ValidDateFormat, String> {

    private String format;
    private boolean allowNull;

    @Override
    public void initialize(ValidDateFormat annotation) {
        this.format = annotation.format();
        this.allowNull = annotation.allowNull();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (allowNull && value == null) {
            return true; // Valid if null is allowed
        }

        if (value == null) {
            return false; // Invalid if null is not allowed
        }

        try {
            // Check if the value can be formatted to the desired pattern
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
            LocalDateTime result = LocalDateTime.parse(value, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false; // Invalid format
        }
    }
}
