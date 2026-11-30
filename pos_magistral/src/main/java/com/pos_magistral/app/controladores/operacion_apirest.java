package com.pos_magistral.app.controladores;
import com.pos_magistral.app.entidades.pedido;
import com.pos_magistral.app.entidades.usuario;
import com.pos_magistral.app.repositorio.insumo_repositorio;
import com.pos_magistral.app.repositorio.pedido_repositorio;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
@RestController
@RequestMapping("/api")
public class operacion_apirest {
    private final pedido_repositorio pedidoRepositorio;
    private final insumo_repositorio insumoRepositorio;
    public operacion_apirest(pedido_repositorio pedidoRepositorio, insumo_repositorio insumoRepositorio) {
        this.pedidoRepositorio = pedidoRepositorio;
        this.insumoRepositorio = insumoRepositorio;
    }
    private static boolean noAdmin(HttpSession s) {
        return !usuario.ROL_ADMIN.equals(s.getAttribute("rol"));
    }
    // Inventario completo
    @GetMapping("/inventario")
    public ResponseEntity<?> inventario(HttpSession s) {
        if (noAdmin(s)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(insumoRepositorio.findAllByOrderByNombreAsc());
    }
    // Órdenes que están en cocina (pendientes y en preparación)
    @GetMapping("/cocina")
    public ResponseEntity<?> cocina(HttpSession s) {
        if (noAdmin(s)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(pedidoRepositorio.findByEstadoCocinaInOrderByFechaAsc(
                List.of(pedido.COCINA_PENDIENTE, pedido.COCINA_PREPARANDO)));
    }
    // Todos los pedidos a domicilio con su estado de entrega
    @GetMapping("/domicilios")
    public ResponseEntity<?> domicilios(HttpSession s) {
        if (noAdmin(s)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(pedidoRepositorio.findByTipoOrderByFechaDesc(pedido.TIPO_DOMICILIO));
    }
}