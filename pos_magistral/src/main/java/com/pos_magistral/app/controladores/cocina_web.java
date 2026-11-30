package com.pos_magistral.app.controladores;
import com.pos_magistral.app.entidades.pedido;
import com.pos_magistral.app.repositorio.pedido_repositorio;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
@Controller
public class cocina_web {
    private final pedido_repositorio pedidoRepositorio;
    public cocina_web(pedido_repositorio pedidoRepositorio) {
        this.pedidoRepositorio = pedidoRepositorio;
    }
    // ===================== COCINERO =====================
    // Tablero: las órdenes de hoy que faltan por preparar, en orden de llegada
    @GetMapping("/cocina/tablero")
    public String tablero(Model model) {
        LocalDateTime hoy = LocalDate.now().atStartOfDay();
        List<pedido> pendientes = new ArrayList<>();
        List<pedido> preparando = new ArrayList<>();
        for (pedido p : pedidoRepositorio.findByEstadoCocinaInOrderByFechaAsc(
                List.of(pedido.COCINA_PENDIENTE, pedido.COCINA_PREPARANDO))) {
            if (pedido.CANCELADO.equals(p.getEstado())
                    || p.getFecha() == null
                    || p.getFecha().isBefore(hoy)
                    || !p.isRequiereCocina()) {
                continue;
            }
            if (pedido.COCINA_PREPARANDO.equals(p.getEstadoCocina())) {
                preparando.add(p);
            } else {
                pendientes.add(p);
            }
        }
        java.util.Comparator<pedido> orden = java.util.Comparator.comparing((pedido x) -> !x.isPrioritario())
                .thenComparing(pedido::getFecha);
        pendientes.sort(orden);
        preparando.sort(orden);
        model.addAttribute("titulo", "Cocina | MAGISTRAL");
        model.addAttribute("pendientes", pendientes);
        model.addAttribute("preparando", preparando);
        return "cocina/tablero";
    }
    @PostMapping("/cocina/pedidos/{id}/preparar")
    public String preparar(@PathVariable("id") String id, HttpSession sesion, RedirectAttributes ra) {
        return cambiar(id, pedido.COCINA_PENDIENTE, pedido.COCINA_PREPARANDO, sesion, ra, "/cocina/tablero");
    }
    @PostMapping("/cocina/pedidos/{id}/listo")
    public String listo(@PathVariable("id") String id, HttpSession sesion, RedirectAttributes ra) {
        return cambiar(id, pedido.COCINA_PREPARANDO, pedido.COCINA_LISTO, sesion, ra, "/cocina/tablero");
    }
    // ===================== MESERO =====================
    // El mesero avisa que ya sirvió la orden que cocina dejó lista
    @PostMapping("/mesero/pedidos/{id}/servido")
    public String servido(@PathVariable("id") String id, HttpSession sesion, RedirectAttributes ra) {
        return cambiar(id, pedido.COCINA_LISTO, pedido.COCINA_SERVIDO, sesion, ra, "/mesero/mesas");
    }
    // ===================== AUXILIARES =====================
    // Cambia el estado de cocina solo si el pedido sigue en el estado esperado
    private String cambiar(String id, String desde, String hacia, HttpSession sesion,
                           RedirectAttributes ra, String destino) {
        Optional<pedido> op = pedidoRepositorio.findById(id);
        if (op.isEmpty()) {
            ra.addFlashAttribute("error", "El pedido no existe.");
            return "redirect:" + destino;
        }
        pedido unPedido = op.get();
        if (pedido.CANCELADO.equals(unPedido.getEstado())) {
            ra.addFlashAttribute("error", "Ese pedido fue cancelado.");
            return "redirect:" + destino;
        }
        if (!desde.equals(unPedido.getEstadoCocina())) {
            ra.addFlashAttribute("error", "La orden #" + unPedido.getNumeroOrden()
                    + " ya cambió de estado. Actualiza la pantalla.");
            return "redirect:" + destino;
        }
        unPedido.setEstadoCocina(hacia);
        unPedido.registrarCambio(hacia, (String) sesion.getAttribute("usuarioNombre"));
        pedidoRepositorio.save(unPedido);
        ra.addFlashAttribute("mensaje", "Orden #" + unPedido.getNumeroOrden() + ": "
                + unPedido.getEstadoCocinaTexto().toLowerCase() + ".");
        return "redirect:" + destino;
    }
}