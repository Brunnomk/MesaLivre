package com.brunno.mesalivre.auth.otp;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AuthOtpCodeRepository extends JpaRepository<AuthOtpCode, Long> {
    Optional<AuthOtpCode> findTopByEmailAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(
            String email, String purpose
    );
}
