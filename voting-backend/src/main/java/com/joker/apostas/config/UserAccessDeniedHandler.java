package com.joker.apostas.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.joker.apostas.dto.ErrorDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Authenticated users that lack the required role get a clean 403 JSON body.
 *
 * <p>The default handler uses {@code sendError}, which triggers a container
 * error dispatch to {@code /error}. On that dispatch the JWT filter is skipped
 * (OncePerRequestFilter does not filter ERROR dispatches), the request looks
 * anonymous, and the authentication entry point would overwrite the response
 * with 401. Writing the response directly avoids the round trip.</p>
 */
@Component
public class UserAccessDeniedHandler implements AccessDeniedHandler {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        OBJECT_MAPPER.writeValue(response.getOutputStream(),
                new ErrorDto("Sem permissão para efetuar esta operação."));
    }
}
