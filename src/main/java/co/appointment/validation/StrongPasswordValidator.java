package co.appointment.validation;

import co.appointment.customAnnotations.StrongPassword;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.ArrayList;
import java.util.List;
import org.springframework.util.StringUtils;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {
    @Override
    public boolean isValid(final String password, final ConstraintValidatorContext context) {
        if (!StringUtils.hasText(password)) {
            return true;
        }
        final List<String> errors = new ArrayList<>();
        if (password.length() < 8 || password.length() > 64) {
            errors.add("Must be between 8 and 64 characters");
        }
        if (!password.matches(".*[A-Z].*")) {
            errors.add("Must contain at least one uppercase letter");
        }
        if (!password.matches(".*[a-z].*")) {
            errors.add("Must contain at least one lowercase letter");
        }

        if (!password.matches(".*\\d.*")) {
            errors.add("Must contain at least one digit");
        }

        if (!password.matches(".*[@#$%^&+=!*()_-].*")) {
            errors.add("Must contain at least one special character");
        }
        if (password.contains(" ")) {
            errors.add("Must not contain whitespace");
        }

        if (errors.isEmpty()) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        errors.forEach(
                error -> context.buildConstraintViolationWithTemplate(error).addConstraintViolation());
        return false;
    }
}
