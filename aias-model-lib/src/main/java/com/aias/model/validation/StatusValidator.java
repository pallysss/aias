package com.aias.model.validation;

import com.aias.model.common.UserStatus;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StatusValidator implements ConstraintValidator<ValidStatus, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || UserStatus.ALL.contains(value);
    }
}
