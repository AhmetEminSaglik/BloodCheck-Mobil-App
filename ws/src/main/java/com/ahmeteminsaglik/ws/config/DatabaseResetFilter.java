package com.ahmeteminsaglik.ws.config;

import com.ahmeteminsaglik.ws.business.concretes.database.DatabaseResetState;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Veritabani sifirlanirken gelen istekleri kuyruga almadan 503 ile reddeder.
 * Sadece sifirlama durumunu soran uc ve CORS on-istekleri gecer.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DatabaseResetFilter extends OncePerRequestFilter {
    static final String STATUS_PATH = "/public/db-reset-status";

    private final DatabaseResetState resetState;

    public DatabaseResetFilter(DatabaseResetState resetState) {
        this.resetState = resetState;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !resetState.isInProgress()
                || "OPTIONS".equalsIgnoreCase(request.getMethod())
                || request.getRequestURI().endsWith(STATUS_PATH);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"success\":false,\"message\":\"Database is being reset. Please try again in a moment.\"}");
    }
}
