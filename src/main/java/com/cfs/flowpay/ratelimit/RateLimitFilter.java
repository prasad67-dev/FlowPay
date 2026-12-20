
package com.cfs.flowpay.ratelimit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final ApiRateLimiter rateLimiter;

    public RateLimitFilter(ApiRateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        return request.getMethod().equalsIgnoreCase("OPTIONS")
                || request.getRequestURI().equals("/actuator/health");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String apiKey = request.getHeader("X-Api-Key");

        String clientKey;

        if (apiKey != null && !apiKey.isBlank()) {
            clientKey = "API:" + hash(apiKey);
        } else {
            clientKey = "IP:" + request.getRemoteAddr();
        }

        if (rateLimiter.allowRequest(clientKey)) {

            filterChain.doFilter(request, response);

        } else {

            long retryAfter =
                    rateLimiter.retryAfterSeconds(clientKey);

            response.setStatus(429);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setHeader(
                    "Retry-After",
                    String.valueOf(retryAfter)
            );

            response.getWriter().write(
                    """
                    {
                      "status": 429,
                      "error": "Too Many Requests",
                      "message": "API request limit exceeded. Please try again later."
                    }
                    """
            );
        }
    }

    private String hash(String value) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "SHA-256 algorithm unavailable", e
            );
        }
    }
}
