package com.brunno.mesalivre.repository;

import com.brunno.mesalivre.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findByRestauranteIdOrderByOrdemAscIdAsc(Long restauranteId);

    List<MenuItem> findByRestauranteIdAndDisponivelHojeTrueOrderByOrdemAscIdAsc(Long restauranteId);
}
