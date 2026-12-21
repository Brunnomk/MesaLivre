package com.brunno.mesalivre.auth.otp;

import com.brunno.mesalivre.dto.auth.AuthResponse;
import com.brunno.mesalivre.dto.auth.UsuarioResponse;
import com.brunno.mesalivre.mail.ResendEmailService;
import com.brunno.mesalivre.model.Usuario;
import com.brunno.mesalivre.repository.UsuarioRepository;
import com.brunno.mesalivre.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/auth/otp")
public class AuthOtpController {

    private final OtpAuthService otpAuthService;
    private final ResendEmailService resendEmailService;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    public AuthOtpController(
            OtpAuthService otpAuthService,
            ResendEmailService resendEmailService,
            UsuarioRepository usuarioRepository,
            JwtService jwtService
    ) {
        this.otpAuthService = otpAuthService;
        this.resendEmailService = resendEmailService;
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
    }

    public record RequestOtpBody(String email, String purpose) {}
    public record VerifyOtpBody(String email, String purpose, String code) {}

    @PostMapping("/request")
    public ResponseEntity<?> requestOtp(@RequestBody RequestOtpBody body) {
        if (body == null || body.email() == null || body.email().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "E-mail obrigatório"));
        }

        String purpose = (body.purpose() == null || body.purpose().isBlank()) ? "LOGIN" : body.purpose();
        String code = otpAuthService.generateAndStore(body.email(), purpose);
        resendEmailService.sendOtpCode(body.email().trim(), code);

        return ResponseEntity.ok(Map.of("status", "SENT"));
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpBody body) {
        if (body == null || body.email() == null || body.email().isBlank() || body.code() == null || body.code().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "E-mail e código são obrigatórios"));
        }

        String emailNormalizado = body.email().trim().toLowerCase(Locale.ROOT);
        boolean valid = otpAuthService.verify(emailNormalizado, body.purpose(), body.code());
        if (!valid) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("valid", false));
        }

        Usuario usuario = usuarioRepository.findByEmail(emailNormalizado).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "valid", true,
                    "error", "Usuário não encontrado para este e-mail"
            ));
        }

        String token = jwtService.gerarToken(usuario);
        Long restauranteId = usuario.getRestaurante() != null ? usuario.getRestaurante().getId() : null;
        UsuarioResponse usuarioResponse = new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil(),
                restauranteId
        );

        return ResponseEntity.ok(AuthResponse.of(token, usuarioResponse));
    }
}
