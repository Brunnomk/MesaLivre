package com.brunno.mesalivre.controller;

import com.brunno.mesalivre.auth.otp.OtpAuthService;
import com.brunno.mesalivre.model.Usuario;
import com.brunno.mesalivre.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/auth/password")
@RequiredArgsConstructor
public class AuthPasswordController {

    private final OtpAuthService otpAuthService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public record ResetPasswordBody(String email, String code, String newPassword) {}

    @PostMapping("/reset")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordBody body) {
        if (body == null
                || body.email() == null || body.email().isBlank()
                || body.code() == null || body.code().isBlank()
                || body.newPassword() == null || body.newPassword().length() < 6) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "E-mail, código e nova senha (mín. 6 caracteres) são obrigatórios"));
        }

        String emailNormalizado = body.email().trim().toLowerCase(Locale.ROOT);
        boolean valid = otpAuthService.verify(emailNormalizado, "RESET_PASSWORD", body.code().trim());
        if (!valid) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Código inválido ou expirado"));
        }

        Usuario usuario = usuarioRepository.findByEmail(emailNormalizado).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Usuário não encontrado"));
        }

        usuario.setSenha(passwordEncoder.encode(body.newPassword()));
        usuarioRepository.save(usuario);

        return ResponseEntity.ok(Map.of("status", "PASSWORD_UPDATED"));
    }
}
