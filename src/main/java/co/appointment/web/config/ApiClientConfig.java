package co.appointment.web.config;

import co.appointment.config.ApplicationConfigurationProperties;
import co.appointment.config.OAuth2ConfigurationProperties;
import co.appointment.web.client.KeycloakApiClient;
import co.appointment.web.interceptor.CustomRequestInterceptor;
import co.appointment.web.oauth2.AccessTokenRepository;
import co.appointment.web.oauth2.client.OAuth2TokenClient;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
@Profile({"!test & !integration"})
public class ApiClientConfig {

    @Bean
    public KeycloakApiClient keycloakApiClient(final ApplicationConfigurationProperties configurationProperties) {
        ApplicationConfigurationProperties.WebClient keycloakWebConfig = configurationProperties.getKeycloakAdmin();

        RestClient restClient = RestClient.builder()
                .baseUrl(keycloakWebConfig.getBaseUrl())
                .requestFactory(requestFactory(keycloakWebConfig.getConnectTimeOutMillis()))
                .requestInterceptor(new CustomRequestInterceptor(accessTokenRepository(keycloakWebConfig.getOauth2())))
                .build();

        RestClientAdapter adapter = RestClientAdapter.create(restClient);

        return HttpServiceProxyFactory.builderFor(adapter).build().createClient(KeycloakApiClient.class);
    }

    private static AccessTokenRepository accessTokenRepository(final OAuth2ConfigurationProperties oauth2Config) {
        RestClient restClient =
                RestClient.builder().baseUrl(oauth2Config.getTokenUrl()).build();
        RestClientAdapter adapter = RestClientAdapter.create(restClient);

        OAuth2TokenClient tokenClient =
                HttpServiceProxyFactory.builderFor(adapter).build().createClient(OAuth2TokenClient.class);

        return new AccessTokenRepository(tokenClient, oauth2Config);
    }

    public static ClientHttpRequestFactory requestFactory(final int connectTimeoutInMillis) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(connectTimeoutInMillis))
                .build();
        return new JdkClientHttpRequestFactory(httpClient);
    }
}
