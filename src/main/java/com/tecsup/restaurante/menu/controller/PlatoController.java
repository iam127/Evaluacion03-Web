package com.tecsup.restaurante.menu.controller;

import com.tecsup.restaurante.menu.dto.*;
import com.tecsup.restaurante.menu.entity.TipoPlato;
import com.tecsup.restaurante.menu.service.PlatoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/platos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PlatoController {

    private final PlatoService platoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PlatoDTO>>> obtenerTodos() {
        List<PlatoDTO> platos = platoService.obtenerTodos();
        return ResponseEntity.ok(ApiResponse.success("Platos obtenidos exitosamente", platos));
    }

    @GetMapping("/activos")
    public ResponseEntity<ApiResponse<List<PlatoDTO>>> obtenerActivos() {
        List<PlatoDTO> platos = platoService.obtenerActivos();
        return ResponseEntity.ok(ApiResponse.success("Platos activos obtenidos exitosamente", platos));
    }

    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<ApiResponse<List<PlatoDTO>>> obtenerPorTipo(@PathVariable TipoPlato tipo) {
        List<PlatoDTO> platos = platoService.obtenerPorTipo(tipo);
        return ResponseEntity.ok(ApiResponse.success("Platos obtenidos por tipo", platos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PlatoDTO>> obtenerPorId(@PathVariable Long id) {
        PlatoDTO plato = platoService.obtenerPorId(id);
        return ResponseEntity.ok(ApiResponse.success("Plato obtenido exitosamente", plato));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PlatoDTO>> crear(@Valid @RequestBody PlatoDTO platoDTO) {
        PlatoDTO nuevoPlato = platoService.crear(platoDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Plato creado exitosamente", nuevoPlato));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PlatoDTO>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PlatoDTO platoDTO) {
        PlatoDTO platoActualizado = platoService.actualizar(id, platoDTO);
        return ResponseEntity.ok(ApiResponse.success("Plato actualizado exitosamente", platoActualizado));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ApiResponse<Void>> cambiarEstado(@PathVariable Long id) {
        platoService.cambiarEstado(id);
        return ResponseEntity.ok(ApiResponse.success("Estado del plato cambiado exitosamente", null));
    }

    @PostMapping("/{id}/pedido")
    public ResponseEntity<ApiResponse<Void>> procesarPedido(
            @PathVariable Long id,
            @RequestParam Integer cantidad) {
        platoService.procesarPedido(id, cantidad);
        return ResponseEntity.ok(ApiResponse.success(
                "Pedido procesado exitosamente. Stock actualizado.", null));
    }
}