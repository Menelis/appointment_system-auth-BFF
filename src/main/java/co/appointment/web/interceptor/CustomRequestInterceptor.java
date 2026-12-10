package co.appointment.web.interceptor;

import co.appointment.web.oauth2.AccessTokenRepository;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

@RequiredArgsConstructor
public class CustomRequestInterceptor implements ClientHttpRequestInterceptor {

    private final AccessTokenRepository accessTokenRepository;

    @Override
    public ClientHttpResponse intercept(
            final HttpRequest request, final byte[] body, final ClientHttpRequestExecution execution)
            throws IOException {
        final String accessToken = accessTokenRepository.getAccessToken();

        // Add token to request
        request.getHeaders().setBearerAuth(accessToken);
        return execution.execute(request, body);
    }
}
