package com.tecsup.restaurante.menu.service;

import com.tecsup.restaurante.menu.dto.*;
import com.tecsup.restaurante.menu.entity.*;
import com.tecsup.restaurante.menu.exception.*;
import com.tecsup.restaurante.menu.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlatoService {

    private final PlatoRepository platoRepository;
    private final InsumoRepository insumoRepository;
    private final PlatoInsumoRepository platoInsumoRepository;
    private final InsumoService insumoService;

    @Transactional(readOnly = true)
    public List<PlatoDTO> obtenerTodos() {
        log.info("Obteniendo todos los platos");
        return platoRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PlatoDTO> obtenerActivos() {
        log.info("Obteniendo platos activos");
        return platoRepository.findByEstado(true)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PlatoDTO> obtenerPorTipo(TipoPlato tipo) {
        log.info("Obteniendo platos de tipo: {}", tipo);
        return platoRepository.findByTipoAndEstado(tipo, true)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PlatoDTO obtenerPorId(Long id) {
        log.info("Obteniendo plato con ID: {}", id);
        Plato plato = platoRepository.findByIdWithInsumos(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plato no encontrado con ID: " + id));
        return convertirADTOConInsumos(plato);
    }

    @Transactional
    public PlatoDTO crear(PlatoDTO platoDTO) {
        log.info("Creando nuevo plato: {}", platoDTO.getNombre());

        if (platoRepository.existsByNombre(platoDTO.getNombre())) {
            throw new BusinessException("Ya existe un plato con el nombre: " + platoDTO.getNombre());
        }

        Plato plato = convertirAEntidad(platoDTO);
        plato.setEstado(true);

        // Agregar insumos si vienen en el DTO
        if (platoDTO.getInsumos() != null && !platoDTO.getInsumos().isEmpty()) {
            for (PlatoInsumoDTO insumoDTO : platoDTO.getInsumos()) {
                Insumo insumo = insumoRepository.findById(insumoDTO.getIdInsumo())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Insumo no encontrado con ID: " + insumoDTO.getIdInsumo()));

                PlatoInsumo platoInsumo = PlatoInsumo.builder()
                        .insumo(insumo)
                        .cantidadUsada(insumoDTO.getCantidadUsada())
                        .build();

                plato.agregarInsumo(platoInsumo);
            }
        }

        Plato platoGuardado = platoRepository.save(plato);

        log.info("Plato creado exitosamente con ID: {}", platoGuardado.getIdPlato());
        return convertirADTOConInsumos(platoGuardado);
    }

    @Transactional
    public PlatoDTO actualizar(Long id, PlatoDTO platoDTO) {
        log.info("Actualizando plato con ID: {}", id);

        Plato platoExistente = platoRepository.findByIdWithInsumos(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plato no encontrado con ID: " + id));

        platoExistente.setNombre(platoDTO.getNombre());
        platoExistente.setTipo(platoDTO.getTipo());
        platoExistente.setPrecio(platoDTO.getPrecio());
        platoExistente.setDescripcion(platoDTO.getDescripcion());

        // Actualizar insumos si vienen en el DTO
        if (platoDTO.getInsumos() != null) {
            // Limpiar insumos existentes
            platoExistente.getInsumos().clear();

            // Agregar nuevos insumos
            for (PlatoInsumoDTO insumoDTO : platoDTO.getInsumos()) {
                Insumo insumo = insumoRepository.findById(insumoDTO.getIdInsumo())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Insumo no encontrado con ID: " + insumoDTO.getIdInsumo()));

                PlatoInsumo platoInsumo = PlatoInsumo.builder()
                        .insumo(insumo)
                        .cantidadUsada(insumoDTO.getCantidadUsada())
                        .build();

                platoExistente.agregarInsumo(platoInsumo);
            }
        }

        Plato platoActualizado = platoRepository.save(platoExistente);

        log.info("Plato actualizado exitosamente");
        return convertirADTOConInsumos(platoActualizado);
    }

    @Transactional
    public void cambiarEstado(Long id) {
        log.info("Cambiando estado del plato con ID: {}", id);

        Plato plato = platoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plato no encontrado con ID: " + id));

        plato.setEstado(!plato.getEstado());
        platoRepository.save(plato);

        log.info("Estado del plato cambiado a: {}", plato.getEstado());
    }

    @Transactional
    public void procesarPedido(Long idPlato, Integer cantidad) {
        log.info("Procesando pedido de {} unidades del plato ID: {}", cantidad, idPlato);

        Plato plato = platoRepository.findByIdWithInsumos(idPlato)
                .orElseThrow(() -> new ResourceNotFoundException("Plato no encontrado con ID: " + idPlato));

        if (!plato.getEstado()) {
            throw new BusinessException("El plato no está disponible");
        }

        // Descontar stock de cada insumo
        for (PlatoInsumo platoInsumo : plato.getInsumos()) {
            insumoService.descontarStock(
                    platoInsumo.getInsumo().getIdInsumo(),
                    platoInsumo.getCantidadUsada().multiply(new java.math.BigDecimal(cantidad))
            );
        }

        log.info("Pedido procesado exitosamente. Stock de insumos actualizado.");
    }

    private PlatoDTO convertirADTO(Plato plato) {
        return PlatoDTO.builder()
                .idPlato(plato.getIdPlato())
                .nombre(plato.getNombre())
                .tipo(plato.getTipo())
                .precio(plato.getPrecio())
                .descripcion(plato.getDescripcion())
                .estado(plato.getEstado())
                .build();
    }

    private PlatoDTO convertirADTOConInsumos(Plato plato) {
        List<PlatoInsumoDTO> insumosDTO = plato.getInsumos()
                .stream()
                .map(this::convertirPlatoInsumoADTO)
                .collect(Collectors.toList());

        return PlatoDTO.builder()
                .idPlato(plato.getIdPlato())
                .nombre(plato.getNombre())
                .tipo(plato.getTipo())
                .precio(plato.getPrecio())
                .descripcion(plato.getDescripcion())
                .estado(plato.getEstado())
                .insumos(insumosDTO)
                .build();
    }

    private PlatoInsumoDTO convertirPlatoInsumoADTO(PlatoInsumo platoInsumo) {
        return PlatoInsumoDTO.builder()
                .idPlatoInsumo(platoInsumo.getIdPlatoInsumo())
                .idInsumo(platoInsumo.getInsumo().getIdInsumo())
                .nombreInsumo(platoInsumo.getInsumo().getNombre())
                .unidadMedida(platoInsumo.getInsumo().getUnidadMedida())
                .cantidadUsada(platoInsumo.getCantidadUsada())
                .build();
    }

    private Plato convertirAEntidad(PlatoDTO dto) {
        return Plato.builder()
                .nombre(dto.getNombre())
                .tipo(dto.getTipo())
                .precio(dto.getPrecio())
                .descripcion(dto.getDescripcion())
                .build();
    }
}