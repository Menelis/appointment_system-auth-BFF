package co.appointment.config;

import java.util.Map;
import lombok.Data;

@Data
public class OAuth2ConfigurationProperties {
    private String tokenUrl;
    private Map<String, String> properties;
}
