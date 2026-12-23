package com.brunno.mesalivre.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "menu_dia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuDia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurante_id", nullable = false)
    private Restaurante restaurante;

    @Column(nullable = false)
    private LocalDate data;

    @Column(nullable = false, length = 120)
    private String nomePrato;

    @Column(length = 400)
    private String descricao;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(length = 255)
    private String alergenos;

    @Column(nullable = false)
    @Builder.Default
    private Boolean esgotado = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativo = true;
}
