package co.appointment.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app")
public class ApplicationConfigurationProperties {
    private String realm;

    private WebClient keycloakApi;

    @Data
    public static class WebClient {
        private String baseUrl;
        private boolean enabled;
        private int connectTimeOutMillis;
        private OAuth2ConfigurationProperties oauth2;
    }
}
