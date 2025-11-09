package com.tecsup.restaurante.menu.service;

import com.tecsup.restaurante.menu.dto.InsumoDTO;
import com.tecsup.restaurante.menu.entity.Insumo;
import com.tecsup.restaurante.menu.exception.*;
import com.tecsup.restaurante.menu.repository.InsumoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InsumoService {

    private final InsumoRepository insumoRepository;

    @Transactional(readOnly = true)
    public List<InsumoDTO> obtenerTodos() {
        log.info("Obteniendo todos los insumos");
        return insumoRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InsumoDTO> obtenerActivos() {
        log.info("Obteniendo insumos activos");
        return insumoRepository.findByEstado(true)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InsumoDTO obtenerPorId(Long id) {
        log.info("Obteniendo insumo con ID: {}", id);
        Insumo insumo = insumoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insumo no encontrado con ID: " + id));
        return convertirADTO(insumo);
    }

    @Transactional(readOnly = true)
    public List<InsumoDTO> obtenerInsumosConStockBajo() {
        log.info("Obteniendo insumos con stock bajo");
        return insumoRepository.findInsumosConStockBajo()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public InsumoDTO crear(InsumoDTO insumoDTO) {
        log.info("Creando nuevo insumo: {}", insumoDTO.getNombre());

        if (insumoRepository.existsByNombre(insumoDTO.getNombre())) {
            throw new BusinessException("Ya existe un insumo con el nombre: " + insumoDTO.getNombre());
        }

        Insumo insumo = convertirAEntidad(insumoDTO);
        insumo.setEstado(true);
        Insumo insumoGuardado = insumoRepository.save(insumo);

        log.info("Insumo creado exitosamente con ID: {}", insumoGuardado.getIdInsumo());
        return convertirADTO(insumoGuardado);
    }

    @Transactional
    public InsumoDTO actualizar(Long id, InsumoDTO insumoDTO) {
        log.info("Actualizando insumo con ID: {}", id);

        Insumo insumoExistente = insumoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insumo no encontrado con ID: " + id));

        insumoExistente.setNombre(insumoDTO.getNombre());
        insumoExistente.setUnidadMedida(insumoDTO.getUnidadMedida());
        insumoExistente.setStock(insumoDTO.getStock());
        insumoExistente.setStockMinimo(insumoDTO.getStockMinimo());
        insumoExistente.setPrecioCompra(insumoDTO.getPrecioCompra());

        Insumo insumoActualizado = insumoRepository.save(insumoExistente);

        log.info("Insumo actualizado exitosamente");
        return convertirADTO(insumoActualizado);
    }

    @Transactional
    public void cambiarEstado(Long id) {
        log.info("Cambiando estado del insumo con ID: {}", id);

        Insumo insumo = insumoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insumo no encontrado con ID: " + id));

        insumo.setEstado(!insumo.getEstado());
        insumoRepository.save(insumo);

        log.info("Estado del insumo cambiado a: {}", insumo.getEstado());
    }

    @Transactional
    public void descontarStock(Long idInsumo, BigDecimal cantidad) {
        log.info("Descontando {} del insumo ID: {}", cantidad, idInsumo);

        Insumo insumo = insumoRepository.findById(idInsumo)
                .orElseThrow(() -> new ResourceNotFoundException("Insumo no encontrado con ID: " + idInsumo));

        BigDecimal nuevoStock = insumo.getStock().subtract(cantidad);

        if (nuevoStock.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Stock insuficiente para el insumo: " + insumo.getNombre());
        }

        insumo.setStock(nuevoStock);
        insumoRepository.save(insumo);

        if (insumo.isStockBajo()) {
            log.warn("¡ALERTA! El insumo {} tiene stock bajo: {}", insumo.getNombre(), nuevoStock);
        }
    }

    private InsumoDTO convertirADTO(Insumo insumo) {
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

    private Insumo convertirAEntidad(InsumoDTO dto) {
        return Insumo.builder()
                .nombre(dto.getNombre())
                .unidadMedida(dto.getUnidadMedida())
                .stock(dto.getStock())
                .stockMinimo(dto.getStockMinimo())
                .precioCompra(dto.getPrecioCompra())
                .build();
    }
}