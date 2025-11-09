package com.tecsup.restaurante.menu.util;

import com.tecsup.restaurante.menu.dto.*;
import com.tecsup.restaurante.menu.entity.*;

import java.util.List;
import java.util.stream.Collectors;

public class MapperUtils {

    /**
     * Convierte Insumo a InsumoDTO
     */
    public static InsumoDTO toInsumoDTO(Insumo insumo) {
        if (insumo == null) return null;

        return InsumoDTO.builder()
                .idInsumo(insumo.getIdInsumo())
                .nombre(insumo.getNombre())
                .unidadMedida(insumo.getUnidadMedida())
                .stock(insumo.getStock())
                .stockMinimo(insumo.getStockMinimo())
                .precioCompra(insumo.getPrecioCompra())
                .estado(insumo.getEstado())
                .stockBajo(insumo.isStockBajo())
                .build();
    }

    /**
     * Convierte Plato a PlatoDTO
     */
    public static PlatoDTO toPlatoDTO(Plato plato) {
        if (plato == null) return null;

        return PlatoDTO.builder()
                .idPlato(plato.getIdPlato())
                .nombre(plato.getNombre())
                .tipo(plato.getTipo())
                .precio(plato.getPrecio())
                .descripcion(plato.getDescripcion())
                .estado(plato.getEstado())
                .build();
    }

    /**
     * Convierte PlatoInsumo a PlatoInsumoDTO
     */
    public static PlatoInsumoDTO toPlatoInsumoDTO(PlatoInsumo platoInsumo) {
        if (platoInsumo == null) return null;

        return PlatoInsumoDTO.builder()
                .idPlatoInsumo(platoInsumo.getIdPlatoInsumo())
                .idInsumo(platoInsumo.getInsumo().getIdInsumo())
                .nombreInsumo(platoInsumo.getInsumo().getNombre())
                .unidadMedida(platoInsumo.getInsumo().getUnidadMedida())
                .cantidadUsada(platoInsumo.getCantidadUsada())
                .build();
    }

    /**
     * Convierte lista de Insumos a lista de InsumoDTOs
     */
    public static List<InsumoDTO> toInsumoDTOList(List<Insumo> insumos) {
        return insumos.stream()
                .map(MapperUtils::toInsumoDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convierte lista de Platos a lista de PlatoDTOs
     */
    public static List<PlatoDTO> toPlatoDTOList(List<Plato> platos) {
        return platos.stream()
                .map(MapperUtils::toPlatoDTO)
                .collect(Collectors.toList());
    }

    private MapperUtils() {
        // Constructor privado para prevenir instanciación
    }
}
