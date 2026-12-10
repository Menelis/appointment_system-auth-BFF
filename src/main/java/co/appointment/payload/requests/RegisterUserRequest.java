package co.appointment.payload.requests;

import co.appointment.customAnnotations.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(
        @Email @Size(min = 10, max = 60, message = "Email must be between 20 and 100 characters") @NotBlank
        String email,

        @NotBlank @Size(min = 2, max = 100, message = "First Name must be between 2 and 100 characters")
        String firstName,

        @NotBlank @Size(min = 2, max = 100, message = "Last Name must be between 2 and 100 characters")
        String lastName,

        @NotBlank @StrongPassword String password) {}
