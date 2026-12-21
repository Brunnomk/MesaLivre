package com.brunno.mesalivre.auth.otp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class OtpAuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AuthOtpCodeRepository repository;
    private final String pepper;
    private final long ttlMinutes;

    public OtpAuthService(
            AuthOtpCodeRepository repository,
            @Value("${mesalivre.otp.pepper:change-me-in-env}") String pepper,
            @Value("${mesalivre.otp.ttl-minutes:10}") long ttlMinutes
    ) {
        this.repository = repository;
        this.pepper = pepper;
        this.ttlMinutes = ttlMinutes;
    }

    @Transactional
    public String generateAndStore(String rawEmail, String purpose) {
        String email = normalizeEmail(rawEmail);
        String normalizedPurpose = normalizePurpose(purpose);

        String code = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
        OffsetDateTime now = OffsetDateTime.now();

        AuthOtpCode entity = new AuthOtpCode();
        entity.setEmail(email);
        entity.setPurpose(normalizedPurpose);
        entity.setCodeHash(hashCode(email, normalizedPurpose, code));
        entity.setExpiresAt(now.plusMinutes(ttlMinutes));
        entity.setAttempts(0);
        entity.setMaxAttempts(5);

        repository.save(entity);
        return code;
    }

    @Transactional
    public boolean verify(String rawEmail, String purpose, String code) {
        String email = normalizeEmail(rawEmail);
        String normalizedPurpose = normalizePurpose(purpose);

        return repository
                .findTopByEmailAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(email, normalizedPurpose)
                .map(otp -> {
                    OffsetDateTime now = OffsetDateTime.now();
                    if (now.isAfter(otp.getExpiresAt())) {
                        return false;
                    }
                    if (otp.getAttempts() >= otp.getMaxAttempts()) {
                        return false;
                    }

                    otp.setAttempts(otp.getAttempts() + 1);

                    String expectedHash = otp.getCodeHash();
                    String actualHash = hashCode(email, normalizedPurpose, code == null ? "" : code.trim());

                    boolean matches = MessageDigest.isEqual(
                            expectedHash.getBytes(StandardCharsets.UTF_8),
                            actualHash.getBytes(StandardCharsets.UTF_8)
                    );

                    if (matches) {
                        otp.setConsumedAt(now);
                    }
                    repository.save(otp);
                    return matches;
                })
                .orElse(false);
    }

    private String hashCode(String email, String purpose, String code) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String payload = email + "|" + purpose + "|" + code + "|" + pepper;
            byte[] digest = md.digest(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao gerar hash OTP", e);
        }
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizePurpose(String purpose) {
        return (purpose == null || purpose.isBlank()) ? "LOGIN" : purpose.trim().toUpperCase(Locale.ROOT);
    }
}
