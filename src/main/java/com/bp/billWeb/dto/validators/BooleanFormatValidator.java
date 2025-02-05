package com.bp.billWeb.dto.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class BooleanFormatValidator implements ConstraintValidator<ValidBooleanFormat, Object> {

    private boolean allowNull;

    @Override
    public void initialize(ValidBooleanFormat annotation) {
        this.allowNull = annotation.allowNull();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (allowNull && value == null) {
            return true; // Valid if null is allowed
        }

        if (value == null) {
            return false; // Invalid if null is not allowed
        }

        if (value instanceof Boolean) {
            return false;
        }
        return true;

    }
}
