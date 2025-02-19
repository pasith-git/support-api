package com.bp.billWeb.dto.validators;

import java.time.LocalDate;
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
            return true;
        }

        if (value == null) {
            return false;
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
            try {
                LocalDateTime.parse(value, formatter);
            } catch (DateTimeParseException e) {
                LocalDate.parse(value, formatter);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
