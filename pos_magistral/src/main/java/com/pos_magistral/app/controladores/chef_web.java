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
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Controller
public class chef_web {

    private final pedido_repositorio pedidoRepositorio;

    public chef_web(pedido_repositorio pedidoRepositorio) {
        this.pedidoRepositorio = pedidoRepositorio;
    }

    // El chef coordina toda la cocina: ve pendientes, en preparación y listos, y prioriza
    @GetMapping("/chef/comandas")
    public String comandas(Model model) {
        LocalDateTime hoy = LocalDate.now().atStartOfDay();
        List<pedido> pendientes = new ArrayList<>();
        List<pedido> preparando = new ArrayList<>();
        List<pedido> listos = new ArrayList<>();
        for (pedido p : pedidoRepositorio.findByEstadoCocinaInOrderByFechaAsc(
                List.of(pedido.COCINA_PENDIENTE, pedido.COCINA_PREPARANDO, pedido.COCINA_LISTO))) {
            if (pedido.CANCELADO.equals(p.getEstado())
                    || p.getFecha() == null
                    || p.getFecha().isBefore(hoy)
                    || !p.isRequiereCocina()) {
                continue;
            }
            if (pedido.COCINA_PREPARANDO.equals(p.getEstadoCocina())) {
                preparando.add(p);
            } else if (pedido.COCINA_LISTO.equals(p.getEstadoCocina())) {
                listos.add(p);
            } else {
                pendientes.add(p);
            }
        }
        // Prioritarias primero; dentro de cada grupo, por orden de llegada
        Comparator<pedido> orden = Comparator.comparing((pedido p) -> !p.isPrioritario())
                .thenComparing(pedido::getFecha);
        pendientes.sort(orden);
        preparando.sort(orden);
        model.addAttribute("titulo", "Chef | MAGISTRAL");
        model.addAttribute("pendientes", pendientes);
        model.addAttribute("preparando", preparando);
        model.addAttribute("listos", listos);
        return "chef/comandas";
    }

    @PostMapping("/chef/pedidos/{id}/prioridad")
    public String prioridad(@PathVariable("id") String id, HttpSession sesion, RedirectAttributes ra) {
        Optional<pedido> op = pedidoRepositorio.findById(id);
        if (op.isEmpty()) {
            ra.addFlashAttribute("error", "El pedido no existe.");
            return "redirect:/chef/comandas";
        }
        pedido p = op.get();
        p.setPrioritario(!p.isPrioritario());
        p.registrarCambio(p.isPrioritario() ? "PRIORIZADO" : "PRIORIDAD_QUITADA",
                (String) sesion.getAttribute("usuarioNombre"));
        pedidoRepositorio.save(p);
        ra.addFlashAttribute("mensaje", "Orden #" + p.getNumeroOrden()
                + (p.isPrioritario() ? " marcada como prioritaria." : " ya no es prioritaria."));
        return "redirect:/chef/comandas";
    }

    @PostMapping("/chef/pedidos/{id}/preparar")
    public String preparar(@PathVariable("id") String id, HttpSession sesion, RedirectAttributes ra) {
        return cambiar(id, pedido.COCINA_PENDIENTE, pedido.COCINA_PREPARANDO, sesion, ra);
    }

    @PostMapping("/chef/pedidos/{id}/listo")
    public String listo(@PathVariable("id") String id, HttpSession sesion, RedirectAttributes ra) {
        return cambiar(id, pedido.COCINA_PREPARANDO, pedido.COCINA_LISTO, sesion, ra);
    }

    private String cambiar(String id, String desde, String hacia, HttpSession sesion, RedirectAttributes ra) {
        Optional<pedido> op = pedidoRepositorio.findById(id);
        if (op.isEmpty()) {
            ra.addFlashAttribute("error", "El pedido no existe.");
            return "redirect:/chef/comandas";
        }
        pedido p = op.get();
        if (pedido.CANCELADO.equals(p.getEstado())) {
            ra.addFlashAttribute("error", "Ese pedido fue cancelado.");
            return "redirect:/chef/comandas";
        }
        if (!desde.equals(p.getEstadoCocina())) {
            ra.addFlashAttribute("error", "La orden #" + p.getNumeroOrden() + " ya cambió de estado. Actualiza la pantalla.");
            return "redirect:/chef/comandas";
        }
        p.setEstadoCocina(hacia);
        p.registrarCambio(hacia, (String) sesion.getAttribute("usuarioNombre"));
        pedidoRepositorio.save(p);
        ra.addFlashAttribute("mensaje", "Orden #" + p.getNumeroOrden() + ": " + p.getEstadoCocinaTexto().toLowerCase() + ".");
        return "redirect:/chef/comandas";
    }
}