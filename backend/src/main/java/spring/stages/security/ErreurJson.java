package spring.stages.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.firewall.RequestRejectedException;
import org.springframework.security.web.firewall.RequestRejectedHandler;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import spring.stages.dto.ErreurDTO;

// The answers of Spring Security for the API: JSON, never a redirection to /login
@Component
public class ErreurJson implements AuthenticationEntryPoint, AccessDeniedHandler, RequestRejectedHandler {

    @Autowired
    private ObjectMapper objectMapper;

    // No token, or a bad one
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException {
        ecrire(response, 401, "Authentification obligatoire");
    }

    // Good token, wrong role
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException e)
            throws IOException {
        ecrire(response, 403, "Accès interdit");
    }

    // A suspicious URL (// or ;) is refused before the filters: for a page, nothing changes
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, RequestRejectedException e)
            throws IOException {
        if (request.getRequestURI().startsWith("/api/")) {
            ecrire(response, 400, "Demande incorrecte");
        } else {
            response.sendError(400);
        }
    }

    private void ecrire(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), new ErreurDTO(status, message));
    }
}
