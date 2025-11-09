package com.tecsup.restaurante.menu.repository;

import com.tecsup.restaurante.menu.entity.Plato;
import com.tecsup.restaurante.menu.entity.TipoPlato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlatoRepository extends JpaRepository<Plato, Long> {

    List<Plato> findByEstado(Boolean estado);

    List<Plato> findByTipoAndEstado(TipoPlato tipo, Boolean estado);

    Optional<Plato> findByNombreAndEstado(String nombre, Boolean estado);

    boolean existsByNombre(String nombre);

    @Query("SELECT p FROM Plato p LEFT JOIN FETCH p.insumos WHERE p.idPlato = :id")
    Optional<Plato> findByIdWithInsumos(Long id);
}