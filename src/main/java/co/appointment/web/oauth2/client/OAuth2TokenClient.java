package co.appointment.web.oauth2.client;

import co.appointment.web.dto.WebToken;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.PostExchange;

public interface OAuth2TokenClient {

    @PostExchange(contentType = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    ResponseEntity<WebToken> getAccessToken(@RequestBody MultiValueMap<String, String> formData);
}
