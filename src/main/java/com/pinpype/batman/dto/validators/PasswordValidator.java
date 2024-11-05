package com.pinpype.batman.dto.validators;

import com.pinpype.batman.helpers.RuleHelper;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

    private static final String UPPERCASE_PATTERN = ".*[A-Z].*";
    private static final String LOWERCASE_PATTERN = ".*[a-z].*";
    private static final String DIGIT_PATTERN = ".*\\d.*";
    private static final String SPECIAL_CHARACTER_PATTERN = ".*[!@#$%^&*(),.?\":{}|<>].*";
    private boolean isNullable;

    @Override
    public void initialize(ValidPassword annotation) {
        this.isNullable = annotation.isNullable();
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (isNullable) {
            return true;
        } else {

            if (password == null) {
                return false;
            }

            boolean hasUppercase = password.matches(UPPERCASE_PATTERN);
            boolean hasLowercase = password.matches(LOWERCASE_PATTERN);
            boolean hasDigit = password.matches(DIGIT_PATTERN);
            boolean hasSpecialChar = password.matches(SPECIAL_CHARACTER_PATTERN);
            boolean isGreaterOrEqual = password.length() >= RuleHelper.PASSWORD_LENGTH;

            if (!hasUppercase) {
                context.buildConstraintViolationWithTemplate("Password must contain at least one uppercase letter.")
                        .addConstraintViolation();
            }

            if (!hasLowercase) {
                context.buildConstraintViolationWithTemplate("Password must contain at least one lowercase letter.")
                        .addConstraintViolation();
            }

            if (!hasDigit) {
                context.buildConstraintViolationWithTemplate("Password must contain at least one digit.")
                        .addConstraintViolation();
            }

            if (!hasSpecialChar) {
                context.buildConstraintViolationWithTemplate("Password must contain at least one special character.")
                        .addConstraintViolation();
            }

            if (!isGreaterOrEqual) {
                context.buildConstraintViolationWithTemplate(
                        String.format("Password must be greater or equal than %s", RuleHelper.PASSWORD_LENGTH))
                        .addConstraintViolation();
            }

            return hasUppercase && hasLowercase && hasDigit && hasSpecialChar;
        }
    }
}