package co.appointment.web.oauth2;

import static co.appointment.util.JwtUtils.decodedJwt;
import static co.appointment.util.JwtUtils.jwtExpired;

import co.appointment.config.OAuth2ConfigurationProperties;
import co.appointment.web.dto.WebToken;
import co.appointment.web.oauth2.client.OAuth2TokenClient;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.util.SerializationUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;

@RequiredArgsConstructor
@Slf4j
@SuppressWarnings({"HiddenField"})
public class AccessTokenRepository {

    private final OAuth2TokenClient tokenClient;
    private final OAuth2ConfigurationProperties oauth2Config;

    private final Object lock = new Object();
    private volatile WebToken webToken;

    public String getAccessToken() {
        if (needNewToken(webToken)) {
            synchronized (lock) {
                if (needNewToken(webToken)) {
                    webToken = getNewAccessToken();
                }
            }
        }
        return webToken.accessToken();
    }

    private WebToken getNewAccessToken() {
        if (oauth2Config.getProperties() == null || oauth2Config.getProperties().isEmpty()) {
            throw new RuntimeException("OAuth2 properties cannot be null or empty");
        }

        if (log.isTraceEnabled()) {
            log.trace("### Access Token has expired. Requesting a new access token... ##");
        }

        ResponseEntity<WebToken> httpTokenResponse =
                tokenClient.getAccessToken(MultiValueMap.fromSingleValue(oauth2Config.getProperties()));

        if (httpTokenResponse.getStatusCode().is2xxSuccessful()) {
            if (!httpTokenResponse.hasBody()) {
                throw new RuntimeException("Identity provider response was empty");
            }

            if (log.isTraceEnabled()) {
                log.trace("Web Token Object=[{}]", httpTokenResponse.getBody());
            }
            return httpTokenResponse.getBody();
        }

        webToken = null;

        throw HttpClientErrorException.create(
                httpTokenResponse.getStatusCode(),
                httpTokenResponse.getStatusCode().toString(),
                httpTokenResponse.getHeaders(),
                SerializationUtils.serialize(httpTokenResponse.getBody()),
                StandardCharsets.UTF_8);
    }

    private boolean needNewToken(final WebToken webToken) {
        if (webToken != null && StringUtils.hasText(webToken.accessToken())) {
            return jwtExpired(decodedJwt(webToken.accessToken()));
        }
        return true;
    }
}
