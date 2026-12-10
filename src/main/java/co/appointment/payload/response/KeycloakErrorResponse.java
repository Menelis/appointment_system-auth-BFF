package co.appointment.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.util.StringUtils;

public record KeycloakErrorResponse(
        String error,
        String errorMessage,
        @JsonProperty("error_description") String errorDescription) {
    public String resolvedMessage() {
        return StringUtils.hasText(errorMessage)
                ? errorMessage
                : StringUtils.hasText(errorDescription)
                        ? errorDescription
                        : StringUtils.hasText(error) ? error : "Unknown Keycloak error";
    }
}
