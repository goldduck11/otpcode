package ru.courseproject.otpcode.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

public class ApiRequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(ApiRequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!request.getRequestURI().startsWith("/api/")) {
            filterChain.doFilter(request, response);
            return;
        }

        String requestId = UUID.randomUUID().toString().substring(0, 8);
        long startedAt = System.currentTimeMillis();
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String query = request.getQueryString();
        String clientIp = request.getRemoteAddr();

        log.info("[{}] -> {} {}{} ip={}",
                requestId, method, uri, query == null ? "" : "?" + query, clientIp);

        if (log.isDebugEnabled()) {
            log.debug("[{}] headers authorizationPresent={} contentType={} userAgent={}",
                    requestId,
                    request.getHeader("Authorization") != null,
                    request.getContentType(),
                    request.getHeader("User-Agent"));
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = System.currentTimeMillis() - startedAt;
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication == null ? "anonymous" : authentication.getName();
            log.info("[{}] <- {} {} status={} durationMs={} user={}",
                    requestId, method, uri, response.getStatus(), durationMs, username);
        }
    }
}
