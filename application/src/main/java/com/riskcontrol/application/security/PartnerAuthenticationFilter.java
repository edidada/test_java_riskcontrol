package com.riskcontrol.application.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.FilterChain;
import javax.servlet.ServletInputStream;
import javax.servlet.ServletOutputStream;
import javax.servlet.ReadListener;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Component
public class PartnerAuthenticationFilter extends OncePerRequestFilter {

    private final JdbcTemplate jdbcTemplate;
    private final boolean enforce;
    private final long maxClockSkewSeconds;

    public PartnerAuthenticationFilter(JdbcTemplate jdbcTemplate,
                                       @Value("${risk.access.enforce:false}") boolean enforce,
                                       @Value("${risk.access.max-clock-skew-seconds:300}") long maxClockSkewSeconds) {
        this.jdbcTemplate = jdbcTemplate;
        this.enforce = enforce;
        this.maxClockSkewSeconds = maxClockSkewSeconds;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.endsWith("/api/v1/health") || path.endsWith("/api/v1/meta/scenes") || "OPTIONS".equals(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws IOException, javax.servlet.ServletException {
        byte[] body = request.getInputStream().readAllBytes();
        String appId = request.getHeader("X-App-Id");
        if (!enforce && isBlank(appId)) {
            filterChain.doFilter(new CachedBodyRequest(request, body), response);
            return;
        }
        try {
            authenticate(request, body, appId);
            filterChain.doFilter(new CachedBodyRequest(request, body), response);
        } catch (SecurityException ex) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"" + ex.getMessage() + "\"}");
        }
    }

    private void authenticate(HttpServletRequest request, byte[] body, String appId) {
        String timestamp = request.getHeader("X-Timestamp");
        String nonce = request.getHeader("X-Nonce");
        String signature = request.getHeader("X-Signature");
        if (isBlank(appId) || isBlank(timestamp) || isBlank(nonce) || isBlank(signature)) {
            throw new SecurityException("missing authentication headers");
        }
        long requestEpoch;
        try {
            requestEpoch = Long.parseLong(timestamp);
        } catch (NumberFormatException ex) {
            throw new SecurityException("invalid timestamp");
        }
        if (Math.abs(Instant.now().getEpochSecond() - requestEpoch) > maxClockSkewSeconds) {
            throw new SecurityException("expired timestamp");
        }
        List<String> secrets = jdbcTemplate.query("select app_secret from rc_partner_app where app_id = ? and status = 1",
                (rs, rowNum) -> rs.getString(1), appId);
        if (secrets.size() != 1) {
            throw new SecurityException("unknown application");
        }
        String canonical = request.getMethod() + "\n" + request.getRequestURI() + "\n" + timestamp + "\n" + nonce + "\n" + sha256(body);
        if (!MessageDigest.isEqual(hmac(secrets.get(0), canonical).getBytes(StandardCharsets.US_ASCII), signature.getBytes(StandardCharsets.US_ASCII))) {
            throw new SecurityException("invalid signature");
        }
        jdbcTemplate.update("delete from rc_api_nonce where expire_time < current_timestamp");
        try {
            jdbcTemplate.update("insert into rc_api_nonce (app_id, nonce, expire_time) values (?, ?, ?)",
                    appId, nonce, Timestamp.from(Instant.now().plusSeconds(maxClockSkewSeconds)));
        } catch (DuplicateKeyException ex) {
            throw new SecurityException("replayed nonce");
        }
    }

    private String hmac(String secret, String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return toHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("unable to calculate signature", ex);
        }
    }

    private String sha256(byte[] bytes) {
        try {
            return toHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (Exception ex) {
            throw new IllegalStateException("unable to hash request body", ex);
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder value = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            value.append(String.format("%02x", b));
        }
        return value.toString();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static class CachedBodyRequest extends HttpServletRequestWrapper {
        private final byte[] body;

        private CachedBodyRequest(HttpServletRequest request, byte[] body) {
            super(request);
            this.body = body;
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream input = new ByteArrayInputStream(body);
            return new ServletInputStream() {
                @Override public boolean isFinished() { return input.available() == 0; }
                @Override public boolean isReady() { return true; }
                @Override public void setReadListener(ReadListener readListener) { }
                @Override public int read() { return input.read(); }
            };
        }
    }
}
