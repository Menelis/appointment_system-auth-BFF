package co.appointment.web.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRepresentationDto {
    private String email;
    private String firstName;
    private String lastName;

    @Builder.Default
    private boolean enabled = true;

    @Builder.Default
    private boolean emailVerified = true;

    private List<CredentialsRepresentationDto> credentials;

    @Builder.Default
    private List<String> requiredActions = new ArrayList<>();

    @Builder.Default
    private Map<String, List<String>> attributes = new HashMap<>();

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CredentialsRepresentationDto {
        @Builder.Default
        private String type = "password";

        private String value;

        @Builder.Default
        private boolean temporary = false;
    }
}
