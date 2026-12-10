package co.appointment.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KeycloakRoleSummary(
        String id,
        String name,
        String description,
        boolean composite,
        boolean clientRole,
        String containerId,
        Map<String, List<String>> attributes) {}
