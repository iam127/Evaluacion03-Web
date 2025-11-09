package com.tecsup.restaurante.menu.controller;

import com.tecsup.restaurante.menu.dto.*;
import com.tecsup.restaurante.menu.service.InsumoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insumos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InsumoController {

    private final InsumoService insumoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<InsumoDTO>>> obtenerTodos() {
        List<InsumoDTO> insumos = insumoService.obtenerTodos();
        return ResponseEntity.ok(ApiResponse.success("Insumos obtenidos exitosamente", insumos));
    }

    @GetMapping("/activos")
    public ResponseEntity<ApiResponse<List<InsumoDTO>>> obtenerActivos() {
        List<InsumoDTO> insumos = insumoService.obtenerActivos();
        return ResponseEntity.ok(ApiResponse.success("Insumos activos obtenidos exitosamente", insumos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InsumoDTO>> obtenerPorId(@PathVariable Long id) {
        InsumoDTO insumo = insumoService.obtenerPorId(id);
        return ResponseEntity.ok(ApiResponse.success("Insumo obtenido exitosamente", insumo));
    }

    @GetMapping("/stock-bajo")
    public ResponseEntity<ApiResponse<List<InsumoDTO>>> obtenerStockBajo() {
        List<InsumoDTO> insumos = insumoService.obtenerInsumosConStockBajo();
        return ResponseEntity.ok(ApiResponse.success("Insumos con stock bajo obtenidos", insumos));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<InsumoDTO>> crear(@Valid @RequestBody InsumoDTO insumoDTO) {
        InsumoDTO nuevoInsumo = insumoService.crear(insumoDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Insumo creado exitosamente", nuevoInsumo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InsumoDTO>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody InsumoDTO insumoDTO) {
        InsumoDTO insumoActualizado = insumoService.actualizar(id, insumoDTO);
        return ResponseEntity.ok(ApiResponse.success("Insumo actualizado exitosamente", insumoActualizado));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ApiResponse<Void>> cambiarEstado(@PathVariable Long id) {
        insumoService.cambiarEstado(id);
        return ResponseEntity.ok(ApiResponse.success("Estado del insumo cambiado exitosamente", null));
    }
}