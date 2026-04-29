package com.clean.code.architecture.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;
import java.util.regex.Pattern;

/**
 * Custom @StrongPassword validation annotation.
 *
 * Enforces:
 *  - At least 8 characters
 *  - At least one uppercase letter
 *  - At least one lowercase letter
 *  - At least one digit
 *  - At least one special character
 *  - No whitespace
 *  - Not a common password (basic blocklist)
 */
@Documented
@Constraint(validatedBy = StrongPassword.StrongPasswordValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface StrongPassword {

    String message() default "Password must be 8-128 characters with uppercase, lowercase, digit, and special character";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

        private static final int MIN_LENGTH = 8;
        private static final int MAX_LENGTH = 128;

        private static final Pattern UPPERCASE   = Pattern.compile("[A-Z]");
        private static final Pattern LOWERCASE   = Pattern.compile("[a-z]");
        private static final Pattern DIGIT       = Pattern.compile("[0-9]");
        private static final Pattern SPECIAL     = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?`~]");
        private static final Pattern WHITESPACE  = Pattern.compile("\\s");

        private static final java.util.Set<String> COMMON_PASSWORDS = java.util.Set.of(
            "password", "password1", "Password1", "Password1!",
            "qwerty123", "admin1234", "letmein1", "welcome1",
            "iloveyou1", "monkey123", "dragon123"
        );

        @Override
        public boolean isValid(String password, ConstraintValidatorContext ctx) {
            if (password == null) return false;

            ctx.disableDefaultConstraintViolation();

            if (password.length() < MIN_LENGTH || password.length() > MAX_LENGTH) {
                ctx.buildConstraintViolationWithTemplate(
                        "Password must be between " + MIN_LENGTH + " and " + MAX_LENGTH + " characters")
                        .addConstraintViolation();
                return false;
            }

            if (!UPPERCASE.matcher(password).find()) {
                addError(ctx, "Password must contain at least one uppercase letter");
                return false;
            }
            if (!LOWERCASE.matcher(password).find()) {
                addError(ctx, "Password must contain at least one lowercase letter");
                return false;
            }
            if (!DIGIT.matcher(password).find()) {
                addError(ctx, "Password must contain at least one digit");
                return false;
            }
            if (!SPECIAL.matcher(password).find()) {
                addError(ctx, "Password must contain at least one special character");
                return false;
            }
            if (WHITESPACE.matcher(password).find()) {
                addError(ctx, "Password must not contain whitespace");
                return false;
            }
            if (COMMON_PASSWORDS.contains(password)) {
                addError(ctx, "Password is too common, please choose a stronger one");
                return false;
            }
            return true;
        }

        private void addError(ConstraintValidatorContext ctx, String msg) {
            ctx.buildConstraintViolationWithTemplate(msg).addConstraintViolation();
        }
    }
}
