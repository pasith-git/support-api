package com.pinpype.batman.dto.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;

public class EnumValidator implements ConstraintValidator<ValidEnum, String> {
    private boolean isNullable;
    private Class<? extends Enum<?>> enumClass;

    @Override
    public void initialize(ValidEnum annotation) {
        this.enumClass = annotation.enumClass();
        this.isNullable = annotation.isNullable();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (isNullable) {
            return true;
        }

        System.out.println(enumClass.getEnumConstants());

        return Arrays.stream(enumClass.getEnumConstants())
                .anyMatch(e -> e.name().equals(value));
    }
}