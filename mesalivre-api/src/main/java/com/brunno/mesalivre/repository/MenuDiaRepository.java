package com.brunno.mesalivre.repository;

import com.brunno.mesalivre.model.MenuDia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MenuDiaRepository extends JpaRepository<MenuDia, Long> {

    List<MenuDia> findByRestauranteIdAndDataOrderByIdAsc(Long restauranteId, LocalDate data);

    Optional<MenuDia> findByIdAndRestauranteId(Long id, Long restauranteId);
}
