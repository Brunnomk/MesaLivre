package com.brunno.mesalivre.controller;

import com.brunno.mesalivre.dto.auth.AuthResponse;
import com.brunno.mesalivre.dto.auth.UsuarioResponse;
import com.brunno.mesalivre.model.Restaurante;
import com.brunno.mesalivre.model.Usuario;
import com.brunno.mesalivre.repository.RestauranteRepository;
import com.brunno.mesalivre.repository.UsuarioRepository;
import com.brunno.mesalivre.security.JwtService;
import com.brunno.mesalivre.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/onboarding")
@RequiredArgsConstructor
public class OnboardingController {

    private final TenantContext tenantContext;
    private final UsuarioRepository usuarioRepository;
    private final RestauranteRepository restauranteRepository;
    private final JwtService jwtService;

    public record CriarRestauranteBody(
            String nome,
            String endereco,
            String telefone,
            String email
    ) {}

    @PostMapping("/restaurante")
    public ResponseEntity<?> criarRestaurante(@RequestBody CriarRestauranteBody body) {
        if (body == null || body.nome() == null || body.nome().isBlank()
                || body.endereco() == null || body.endereco().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Nome e endereço são obrigatórios"));
        }

        var authUser = tenantContext.currentUser();
        Usuario usuario = usuarioRepository.findByEmail(authUser.email())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        if (usuario.getRestaurante() != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Usuário já possui restaurante vinculado"));
        }

        String slugBase = gerarSlug(body.nome());
        String slug = slugBase;
        int sufixo = 2;
        while (restauranteRepository.existsBySlug(slug)) {
            slug = slugBase + "-" + sufixo++;
        }

        Restaurante restaurante = Restaurante.builder()
                .nome(body.nome().trim())
                .slug(slug)
                .endereco(body.endereco().trim())
                .telefone(body.telefone() != null ? body.telefone().trim() : null)
                .email(body.email() != null ? body.email().trim().toLowerCase(Locale.ROOT) : usuario.getEmail())
                .build();

        Restaurante salvo = restauranteRepository.save(restaurante);

        usuario.setRestaurante(salvo);
        usuarioRepository.save(usuario);

        String novoToken = jwtService.gerarToken(usuario);
        UsuarioResponse usuarioResponse = new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil(),
                salvo.getId()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(AuthResponse.of(novoToken, usuarioResponse));
    }

    private String gerarSlug(String nome) {
        String semAcento = Normalizer.normalize(nome, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        String limpo = semAcento.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        return limpo.isBlank() ? "restaurante" : limpo;
    }
}
