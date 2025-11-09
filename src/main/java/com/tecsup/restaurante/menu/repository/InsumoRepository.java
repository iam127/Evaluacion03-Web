package com.tecsup.restaurante.menu.repository;

import com.tecsup.restaurante.menu.entity.Insumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InsumoRepository extends JpaRepository<Insumo, Long> {

    List<Insumo> findByEstado(Boolean estado);

    Optional<Insumo> findByNombreAndEstado(String nombre, Boolean estado);

    @Query("SELECT i FROM Insumo i WHERE i.stock <= i.stockMinimo AND i.estado = true")
    List<Insumo> findInsumosConStockBajo();

    boolean existsByNombre(String nombre);
}