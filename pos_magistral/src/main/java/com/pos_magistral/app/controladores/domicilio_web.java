package com.pos_magistral.app.controladores;
import com.pos_magistral.app.entidades.pedido;
import com.pos_magistral.app.entidades.usuario;
import com.pos_magistral.app.repositorio.pedido_repositorio;
import com.pos_magistral.app.repositorio.usuario_repositorio;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
@Controller
public class domicilio_web {
    private final pedido_repositorio pedidoRepositorio;
    private final usuario_repositorio usuarioRepositorio;
    public domicilio_web(pedido_repositorio pedidoRepositorio, usuario_repositorio usuarioRepositorio) {
        this.pedidoRepositorio = pedidoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }
    // ===================== CAJERO =====================
    // Domicilios de ayer y hoy, con su estado de cocina y de entrega
    @GetMapping("/cajero/domicilios")
    public String cajeroListar(Model model) {
        LocalDateTime desde = LocalDate.now().minusDays(1).atStartOfDay();
        List<pedido> lista = new ArrayList<>();
        for (pedido p : pedidoRepositorio.findByTipoOrderByFechaDesc(pedido.TIPO_DOMICILIO)) {
            if (!pedido.CANCELADO.equals(p.getEstado())
                    && p.getFecha() != null
                    && !p.getFecha().isBefore(desde)) {
                lista.add(p);
            }
        }
        model.addAttribute("titulo", "Domicilios | MAGISTRAL");
        model.addAttribute("pedidos", lista);
        model.addAttribute("domiciliarios", usuarioRepositorio.findByRol(usuario.ROL_DOMICILIARIO));
        return "cajero/domicilios";
    }
    @PostMapping("/cajero/domicilios/{id}/asignar")
    public String asignar(@PathVariable("id") String id,
                          @RequestParam("domiciliarioId") String domiciliarioId,
                          HttpSession sesion,
                          RedirectAttributes ra) {
        Optional<pedido> op = pedidoRepositorio.findById(id);
        if (op.isEmpty() || !op.get().isDomicilio()) {
            ra.addFlashAttribute("error", "El pedido a domicilio no existe.");
            return "redirect:/cajero/domicilios";
        }
        Optional<usuario> od = usuarioRepositorio.findById(domiciliarioId);
        if (od.isEmpty() || !usuario.ROL_DOMICILIARIO.equals(od.get().getRol())) {
            ra.addFlashAttribute("error", "Elige un domiciliario válido.");
            return "redirect:/cajero/domicilios";
        }
        pedido unPedido = op.get();
        String entrega = unPedido.getEstadoEntregaActual();
        if (pedido.CANCELADO.equals(unPedido.getEstado())) {
            ra.addFlashAttribute("error", "Ese pedido fue cancelado.");
            return "redirect:/cajero/domicilios";
        }
        if (pedido.ENTREGA_EN_CAMINO.equals(entrega) || pedido.ENTREGA_ENTREGADO.equals(entrega)) {
            ra.addFlashAttribute("error", "Ese pedido ya salió o ya fue entregado.");
            return "redirect:/cajero/domicilios";
        }
        unPedido.setDomiciliarioId(od.get().getId());
        unPedido.setDomiciliarioNombre(od.get().getNombre());
        unPedido.setEstadoEntrega(pedido.ENTREGA_ASIGNADO);
        unPedido.registrarCambio(pedido.ENTREGA_ASIGNADO, (String) sesion.getAttribute("usuarioNombre"));
        pedidoRepositorio.save(unPedido);
        ra.addFlashAttribute("mensaje", "Orden #" + unPedido.getNumeroOrden()
                + " asignada a " + od.get().getNombre() + ".");
        return "redirect:/cajero/domicilios";
    }
    // ===================== DOMICILIARIO =====================
    @GetMapping("/domiciliario/entregas")
    public String entregas(HttpSession sesion, Model model) {
        String yo = (String) sesion.getAttribute("usuarioId");
        if (yo == null) {
            return "redirect:/login";
        }
        LocalDateTime hoy = LocalDate.now().atStartOfDay();
        List<pedido> activos = new ArrayList<>();
        List<pedido> entregados = new ArrayList<>();
        for (pedido p : pedidoRepositorio.findByDomiciliarioIdOrderByFechaAsc(yo)) {
            if (pedido.CANCELADO.equals(p.getEstado())) {
                continue;
            }
            if (pedido.ENTREGA_ENTREGADO.equals(p.getEstadoEntrega())) {
                if (p.getFecha() != null && !p.getFecha().isBefore(hoy)) {
                    entregados.add(p);
                }
            } else {
                activos.add(p);
            }
        }
        model.addAttribute("titulo", "Mis entregas | MAGISTRAL");
        model.addAttribute("activos", activos);
        model.addAttribute("entregados", entregados);
        return "domiciliario/entregas";
    }
    @PostMapping("/domiciliario/pedidos/{id}/en-camino")
    public String enCamino(@PathVariable("id") String id, HttpSession sesion, RedirectAttributes ra) {
        return avanzar(id, pedido.ENTREGA_ASIGNADO, pedido.ENTREGA_EN_CAMINO, sesion, ra);
    }
    @PostMapping("/domiciliario/pedidos/{id}/entregado")
    public String entregado(@PathVariable("id") String id, HttpSession sesion, RedirectAttributes ra) {
        return avanzar(id, pedido.ENTREGA_EN_CAMINO, pedido.ENTREGA_ENTREGADO, sesion, ra);
    }
    // ===================== AUXILIARES =====================
    private String avanzar(String id, String desde, String hacia, HttpSession sesion, RedirectAttributes ra) {
        String yo = (String) sesion.getAttribute("usuarioId");
        Optional<pedido> op = pedidoRepositorio.findById(id);
        // Solo el domiciliario asignado puede mover su pedido
        if (op.isEmpty() || yo == null || !yo.equals(op.get().getDomiciliarioId())) {
            ra.addFlashAttribute("error", "Ese pedido no está asignado a ti.");
            return "redirect:/domiciliario/entregas";
        }
        pedido unPedido = op.get();
        if (pedido.CANCELADO.equals(unPedido.getEstado())) {
            ra.addFlashAttribute("error", "Ese pedido fue cancelado.");
            return "redirect:/domiciliario/entregas";
        }
        if (!desde.equals(unPedido.getEstadoEntrega())) {
            ra.addFlashAttribute("error", "La orden #" + unPedido.getNumeroOrden()
                    + " ya cambió de estado. Actualiza la pantalla.");
            return "redirect:/domiciliario/entregas";
        }
        // No se sale a entregar algo que cocina no ha terminado
        if (pedido.ENTREGA_EN_CAMINO.equals(hacia) && !pedido.COCINA_LISTO.equals(unPedido.getEstadoCocina())) {
            ra.addFlashAttribute("error", "La cocina todavía no termina la orden #" + unPedido.getNumeroOrden() + ".");
            return "redirect:/domiciliario/entregas";
        }
        unPedido.setEstadoEntrega(hacia);
        unPedido.registrarCambio(hacia, (String) sesion.getAttribute("usuarioNombre"));
        pedidoRepositorio.save(unPedido);
        ra.addFlashAttribute("mensaje", "Orden #" + unPedido.getNumeroOrden() + ": "
                + unPedido.getEstadoEntregaTexto().toLowerCase() + ".");
        return "redirect:/domiciliario/entregas";
    }
}