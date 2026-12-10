package co.appointment.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.interfaces.DecodedJWT;
import java.util.Date;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

@Slf4j
@SuppressWarnings({"HideUtilityClassConstructor"})
public class JwtUtils {

    public static DecodedJWT decodedJwt(final String accessToken) {
        DecodedJWT decodedJWT = null;
        try {
            if (!StringUtils.hasText(accessToken)) {
                log.warn("Access token is null");
                return null;
            }
            decodedJWT = JWT.decode(accessToken);
            if (log.isTraceEnabled()) {
                log.trace(
                        "Access Token issued at=[{}] and expires at=[{}]",
                        decodedJWT.getIssuedAt(),
                        decodedJWT.getExpiresAt());
            }
        } catch (JWTDecodeException exception) {
            log.error(exception.getMessage(), exception);
        }
        return decodedJWT;
    }

    public static boolean jwtExpired(final DecodedJWT decodedJwt) {
        if (decodedJwt != null && decodedJwt.getExpiresAt() != null) {
            return decodedJwt.getExpiresAt().before(new Date());
        }
        return true;
    }
}
