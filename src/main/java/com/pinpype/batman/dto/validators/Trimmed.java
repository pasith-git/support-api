package com.pinpype.batman.dto.validators;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Constraint(validatedBy = TrimmedValidator.class)
@Target({ ElementType.FIELD, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
public @interface Trimmed {
    String message() default "String field must be trimmed";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}