package com.chilegol.chilegol.controller;

import com.chilegol.chilegol.model.Usuario;
import com.chilegol.chilegol.model.Venta;
import com.chilegol.chilegol.service.UsuarioService;
import com.chilegol.chilegol.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/ventas")
@CrossOrigin(origins = "*")
@Tag(name = "Ventas", description = "Gestión de órdenes de compra y descuento de stock")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "Listar todas las ventas")
    public ResponseEntity<List<Venta>> listarTodas() {
        return ResponseEntity.ok(ventaService.listarTodas());
    }

    @GetMapping("/usuario/{idUsuario}")
    @Operation(summary = "Listar historial de compras de un usuario")
    public ResponseEntity<?> listarPorUsuario(@PathVariable Long idUsuario, Authentication auth) {
        Usuario usuario = usuarioService.obtenerPorId(idUsuario);

        boolean esAdminOVendedor = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_VENDEDOR"));

        if (!esAdminOVendedor && !usuario.getCorreo().equalsIgnoreCase(auth.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No tienes permiso para ver las compras de otro usuario");
        }

        return ResponseEntity.ok(ventaService.listarPorUsuario(idUsuario));
    }

    @PostMapping
    @Operation(summary = "Registrar una nueva venta")
    public ResponseEntity<?> registrarVenta(@RequestBody Venta venta, Authentication auth) {
        try {
            if (venta.getUsuario() != null && venta.getUsuario().getIdUsuario() != null) {
                Usuario usuario = usuarioService.obtenerPorId(venta.getUsuario().getIdUsuario());
                boolean esAdminOVendedor = auth.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_VENDEDOR"));

                if (!esAdminOVendedor && !usuario.getCorreo().equalsIgnoreCase(auth.getName())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No puedes registrar compras a nombre de otro usuario");
                }
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(ventaService.registrarVenta(venta));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}