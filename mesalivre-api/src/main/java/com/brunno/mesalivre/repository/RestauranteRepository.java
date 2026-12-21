package com.brunno.mesalivre.repository;

import com.brunno.mesalivre.model.Restaurante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RestauranteRepository extends JpaRepository<Restaurante, Long> {

    boolean existsBySlug(String slug);

    Optional<Restaurante> findBySlug(String slug);
}
