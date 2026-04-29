package com.clean.code.architecture.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import org.owasp.encoder.Encode;

import java.lang.annotation.*;
import java.util.regex.Pattern;

/**
 * @SafeInput - validates that a string field contains no XSS or injection payloads.
 * Apply to any user-supplied text field.
 */
@Documented
@Constraint(validatedBy = SafeInput.SafeInputValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface SafeInput {

    String message() default "Input contains invalid or unsafe characters";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    /** Maximum allowed length for this field */
    int maxLength() default 500;

    class SafeInputValidator implements ConstraintValidator<SafeInput, String> {

        private static final Pattern DANGEROUS_PATTERN = Pattern.compile(
                "(?i)(<script|</script|javascript:|vbscript:|on\\w+=|" +
                "<iframe|<object|<embed|<form|<input|expression\\(|" +
                "'\\s*or\\s+'|--\\s*$|;\\s*drop\\s+table)",
                Pattern.CASE_INSENSITIVE
        );

        private int maxLength;

        @Override
        public void initialize(SafeInput annotation) {
            this.maxLength = annotation.maxLength();
        }

        @Override
        public boolean isValid(String value, ConstraintValidatorContext ctx) {
            if (value == null || value.isBlank()) return true; // use @NotBlank for required

            if (value.length() > maxLength) {
                ctx.disableDefaultConstraintViolation();
                ctx.buildConstraintViolationWithTemplate(
                        "Value must not exceed " + maxLength + " characters")
                        .addConstraintViolation();
                return false;
            }

            // Check OWASP encoder — if encoding changes the value, it was unsafe
            String encoded = Encode.forHtml(value);
            if (!encoded.equals(value)) {
                ctx.disableDefaultConstraintViolation();
                ctx.buildConstraintViolationWithTemplate(
                        "Input contains HTML/XSS characters")
                        .addConstraintViolation();
                return false;
            }

            if (DANGEROUS_PATTERN.matcher(value).find()) {
                ctx.disableDefaultConstraintViolation();
                ctx.buildConstraintViolationWithTemplate(
                        "Input contains potentially malicious content")
                        .addConstraintViolation();
                return false;
            }

            return true;
        }
    }
}
