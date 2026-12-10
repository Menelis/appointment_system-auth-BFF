package co.appointment.service;

import co.appointment.config.ApplicationConfigurationProperties;
// import co.appointment.exception.ServiceException;
import co.appointment.web.client.KeycloakApiClient;
import co.appointment.web.dto.KeycloakRoleSummary;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@Slf4j
public class RoleService {
    private final KeycloakApiClient keycloakApiClient;
    private final ApplicationConfigurationProperties configurationProperties;

    public Optional<KeycloakRoleSummary> getRole(final String role) {

        ResponseEntity<KeycloakRoleSummary> responseEntity =
                keycloakApiClient.getRole(configurationProperties.getRealm(), role);

        if (responseEntity.hasBody() && responseEntity.getStatusCode().is2xxSuccessful()) {
            KeycloakRoleSummary roleSummary = Objects.requireNonNull(responseEntity.getBody());
            if (log.isTraceEnabled()) {
                log.trace("KeycloakRoleSummary=[{}]", roleSummary);
            }
            return Optional.of(roleSummary);
        }
        return Optional.empty();
    }
}
