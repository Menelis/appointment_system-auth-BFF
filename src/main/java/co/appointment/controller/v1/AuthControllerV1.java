package co.appointment.controller.v1;

import static co.appointment.constant.AppConstants.X_CORRELATION_ID;

import co.appointment.dto.UserResponseDto;
import co.appointment.payload.requests.RegisterUserRequest;
import co.appointment.service.UserService;
import jakarta.validation.Valid;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthControllerV1 {
    private final UserService userService;

    @PostMapping("/sign-up")
    public ResponseEntity<UserResponseDto> registerUser(
            @Valid @RequestBody final RegisterUserRequest request,
            @RequestHeader(X_CORRELATION_ID) final UUID xCorrelationId) {
        Optional<UserResponseDto> responseDto = userService.registerUser(request, xCorrelationId);

        return ResponseEntity.ok(responseDto.get());
    }
}
