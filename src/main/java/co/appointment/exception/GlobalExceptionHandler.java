package co.appointment.exception;

import co.appointment.dto.UserResponseDto;
import co.appointment.payload.response.KeycloakErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(final Exception exception) {
        log.error(exception.getMessage(), exception);
        return ResponseEntity.internalServerError()
                .body(UserResponseDto.builder()
                        .success(false)
                        .responseMessage(exception.getClass().getSimpleName())
                        .build());
    }

    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<?> handleServiceException(final ServiceException exception) {
        log.error(exception.getMessage(), exception);
        return ResponseEntity.status(exception.getStatus()).body(exception.getResponseDto());
    }

    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<Object> handleHttpClientErrorException(final HttpClientErrorException exception) {
        log.error(exception.getMessage(), exception);
        KeycloakErrorResponse errorBody = exception.getResponseBodyAs(KeycloakErrorResponse.class);
        String reason = errorBody != null ? errorBody.resolvedMessage() : exception.getStatusText();

        return ResponseEntity.status(exception.getStatusCode())
                .body(UserResponseDto.builder()
                        .success(false)
                        .responseMessage(reason)
                        .build());
    }
}
