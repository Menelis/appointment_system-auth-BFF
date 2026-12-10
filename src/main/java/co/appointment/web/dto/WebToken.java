package co.appointment.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WebToken(
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("expires_in") long expiresIn) {}
