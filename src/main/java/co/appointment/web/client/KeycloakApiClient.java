package co.appointment.web.client;

import co.appointment.web.dto.KeycloakRoleSummary;
import co.appointment.web.dto.KeycloakUserSummary;
import co.appointment.web.dto.UserRepresentationDto;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PostExchange;

public interface KeycloakApiClient {

    @PostExchange(value = "/admin/realms/{realm}/users")
    ResponseEntity<Void> registerUser(
            @PathVariable("realm") String realm, @RequestBody UserRepresentationDto representationDto);

    @GetExchange(value = "/admin/realms/{realm}/users")
    ResponseEntity<List<KeycloakUserSummary>> getUserInfo(
            @PathVariable("realm") String realm, @RequestParam Map<String, Object> queryParams);

    @GetExchange(value = "/admin/realms/{realm}/roles/{role}")
    ResponseEntity<KeycloakRoleSummary> getRole(@PathVariable("realm") String realm, @PathVariable("role") String role);

    @PostExchange(
            value = "/admin/realms/{realm}/users/{userId}/role-mappings/realm",
            contentType = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> mapUserToRole(
            @PathVariable("realm") String realm,
            @PathVariable("userId") String userId,
            @RequestBody List<KeycloakRoleSummary> roles);
}
