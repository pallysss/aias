package com.aias.model.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** The annotated string must be one of the platform roles. Null is considered valid. */
@Documented
@Constraint(validatedBy = RoleValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidRole {
    String message() default "Role must be one of ROLE_ADMIN, ROLE_MANAGER, ROLE_USER";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
