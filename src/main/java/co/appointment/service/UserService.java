package co.appointment.service;

import static co.appointment.constant.AppConstants.CUSTOMER_ROLE;

import co.appointment.config.ApplicationConfigurationProperties;
import co.appointment.dto.UserResponseDto;
import co.appointment.exception.ServiceException;
import co.appointment.mapper.UserMapper;
import co.appointment.payload.requests.RegisterUserRequest;
import co.appointment.web.client.KeycloakApiClient;
import co.appointment.web.dto.KeycloakRoleSummary;
import co.appointment.web.dto.KeycloakUserSummary;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final KeycloakApiClient keycloakApiClient;
    private final UserMapper userMapper;
    private final ApplicationConfigurationProperties configurationProperties;
    private final RoleService roleService;

    public Optional<UserResponseDto> registerUser(final RegisterUserRequest request, final UUID correlationId) {
        if (log.isTraceEnabled()) {
            log.trace("Checking if role=[{}] exists on identity store", CUSTOMER_ROLE);
        }
        KeycloakRoleSummary roleSummary = roleService.getRole(CUSTOMER_ROLE).get();

        ResponseEntity<Void> responseEntity =
                keycloakApiClient.registerUser(configurationProperties.getRealm(), userMapper.mapToDto(request));

        if (log.isTraceEnabled()) {
            log.trace("Create user returned statusCode=[{}]", responseEntity.getStatusCode());
        }
        KeycloakUserSummary createdUser =
                getUserInfo(request.email(), correlationId).get();

        addUserRoleMapping(createdUser, correlationId, roleSummary);

        return Optional.of(UserResponseDto.builder()
                .success(true)
                .correlationId(correlationId)
                .responseMessage("User has been created successfully")
                .build());
    }

    private void addUserRoleMapping(
            final KeycloakUserSummary userSummary, final UUID correlationId, final KeycloakRoleSummary roleSummary) {
        if (log.isTraceEnabled()) {
            log.trace("Mapping user with id=[{}] to role=[{}]", userSummary.id(), CUSTOMER_ROLE);
        }
        if (log.isTraceEnabled()) {
            log.trace("KeycloakRoleSummary=[{}]", roleSummary);
        }
        ResponseEntity<Void> responseEntity = keycloakApiClient.mapUserToRole(
                configurationProperties.getRealm(), userSummary.id(), List.of(roleSummary));
        if (responseEntity.getStatusCode().is2xxSuccessful()) {
            return;
        }
        throw new ServiceException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                UserResponseDto.builder()
                        .success(false)
                        .correlationId(correlationId)
                        .responseMessage("There was an issue mapping userId=[%s] to role=[%s]"
                                .formatted(userSummary.id(), CUSTOMER_ROLE))
                        .build());
    }

    public Optional<KeycloakUserSummary> getUserInfo(final String email, final UUID correlationId) {

        Map<String, Object> queryParams = Map.of("username", email, "exact", "true");
        if (log.isTraceEnabled()) {
            log.trace("Fetching the newly created user with Map=[{}]", queryParams);
        }

        ResponseEntity<List<KeycloakUserSummary>> responseEntity =
                keycloakApiClient.getUserInfo(configurationProperties.getRealm(), queryParams);

        if (log.isTraceEnabled()) {
            log.trace("Found user by email=[{}] returned statusCode=[{}]", email, responseEntity.getStatusCode());
        }

        if (responseEntity.hasBody() && responseEntity.getStatusCode().is2xxSuccessful()) {
            List<KeycloakUserSummary> users = responseEntity.getBody();
            if (users != null && !users.isEmpty()) {
                return Optional.of(users.getFirst());
            }
        }
        return Optional.empty();
    }
}
