package com.brunno.mesalivre.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "menu_itens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurante_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Restaurante restaurante;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 500)
    private String descricao;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(length = 60)
    @Builder.Default
    private String categoria = "PRATO_DO_DIA";

    @Column(name = "disponivel_hoje", nullable = false)
    @Builder.Default
    private Boolean disponivelHoje = true;

    @Column(nullable = false)
    @Builder.Default
    private Integer ordem = 0;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    @PrePersist
    @PreUpdate
    void touch() {
        this.atualizadoEm = Instant.now();
        if (this.categoria == null || this.categoria.isBlank()) {
            this.categoria = "PRATO_DO_DIA";
        }
        if (this.disponivelHoje == null) {
            this.disponivelHoje = true;
        }
        if (this.ordem == null) {
            this.ordem = 0;
        }
    }

    @Column(name = "imagem_url")
    private String imagemUrl;

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }
}
