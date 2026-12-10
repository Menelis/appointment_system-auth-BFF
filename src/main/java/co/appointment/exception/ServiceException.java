package co.appointment.exception;

import co.appointment.dto.UserResponseDto;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ServiceException extends RuntimeException {
    private final HttpStatus status;
    private final UserResponseDto responseDto;

    public ServiceException(final HttpStatus httpStatus, final UserResponseDto response) {
        this.responseDto = response;
        this.status = httpStatus;
    }

    public ServiceException(final HttpStatus httpStatus) {
        this(httpStatus, null);
    }
}
