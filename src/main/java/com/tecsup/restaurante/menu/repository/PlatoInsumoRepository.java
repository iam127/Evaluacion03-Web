package com.tecsup.restaurante.menu.repository;

import com.tecsup.restaurante.menu.entity.PlatoInsumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlatoInsumoRepository extends JpaRepository<PlatoInsumo, Long> {

    List<PlatoInsumo> findByPlatoIdPlato(Long idPlato);

    List<PlatoInsumo> findByInsumoIdInsumo(Long idInsumo);

    void deleteByPlatoIdPlato(Long idPlato);
}