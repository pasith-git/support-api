package com.bp.api.dto.validators;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DateFormatValidator implements ConstraintValidator<ValidDateFormat, String> {

    private String format;
    private boolean allowNull;
    private String invalidDateMessage;

    @Override
    public void initialize(ValidDateFormat annotation) {
        this.format = annotation.format();
        this.allowNull = annotation.allowNull();
        this.invalidDateMessage = annotation.inValidDateMessage();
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
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
                LocalDate.parse(value, formatter);
                return true;
            } catch (DateTimeParseException e) {
            }
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
                LocalDateTime.parse(value, formatter);
                return true;
            } catch (DateTimeParseException e) {
                throw e;
            }
        } catch (DateTimeParseException e) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(this.invalidDateMessage).addConstraintViolation();
            return false;
        }

    }
}