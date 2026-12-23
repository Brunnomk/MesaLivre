package com.brunno.mesalivre.repository;

import com.brunno.mesalivre.model.Mesa;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MesaRepository extends JpaRepository<Mesa, Long> {

    List<Mesa> findByRestauranteId(Long restauranteId);

    Optional<Mesa> findByIdAndRestauranteId(Long id, Long restauranteId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Mesa m WHERE m.id = :id AND m.restaurante.id = :restauranteId")
    Optional<Mesa> findByIdAndRestauranteIdForUpdate(
            @Param("id") Long id,
            @Param("restauranteId") Long restauranteId
    );
}
