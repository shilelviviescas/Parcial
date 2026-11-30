package com.pos_magistral.app.controladores;

import com.pos_magistral.app.entidades.mesa;
import com.pos_magistral.app.entidades.reserva;
import com.pos_magistral.app.repositorio.mesa_repositorio;
import com.pos_magistral.app.repositorio.reserva_repositorio;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class anfitrion_web {

    private final mesa_repositorio mesaRepositorio;
    private final reserva_repositorio reservaRepositorio;

    public anfitrion_web(mesa_repositorio mesaRepositorio, reserva_repositorio reservaRepositorio) {
        this.mesaRepositorio = mesaRepositorio;
        this.reservaRepositorio = reservaRepositorio;
    }

    // El anfitrión ve las mesas, asigna las libres a los clientes que llegan y gestiona reservas
    @GetMapping("/anfitrion/mesas")
    public String mesas(Model model) {
        List<mesa> mesas = mesaRepositorio.findAllByOrderByNumeroAsc();
        long libres = mesas.stream().filter(m -> !mesa.OCUPADA.equals(m.getEstado())).count();
        LocalDate hoy = LocalDate.now();
        List<reserva> reservas = new ArrayList<>();
        for (reserva r : reservaRepositorio.findAllByOrderByFechaAscHoraAsc()) {
            if (r.getFecha() != null && !r.getFecha().isBefore(hoy)) {
                reservas.add(r);
            }
        }
        model.addAttribute("titulo", "Mesas y reservas | MAGISTRAL");
        model.addAttribute("mesas", mesas);
        model.addAttribute("libres", libres);
        model.addAttribute("ocupadas", mesas.size() - libres);
        model.addAttribute("reservas", reservas);
        return "anfitrion/mesas";
    }

    @PostMapping("/anfitrion/mesas/{id}/asignar")
    public String asignar(@PathVariable("id") String id, RedirectAttributes ra) {
        Optional<mesa> om = mesaRepositorio.findById(id);
        if (om.isEmpty()) {
            ra.addFlashAttribute("error", "La mesa no existe.");
            return "redirect:/anfitrion/mesas";
        }
        mesa m = om.get();
        if (mesa.OCUPADA.equals(m.getEstado())) {
            ra.addFlashAttribute("error", "La mesa " + m.getNumero() + " ya está ocupada.");
            return "redirect:/anfitrion/mesas";
        }
        m.setEstado(mesa.OCUPADA);
        mesaRepositorio.save(m);
        ra.addFlashAttribute("mensaje", "Mesa " + m.getNumero() + " asignada. El mesero ya puede tomar el pedido.");
        return "redirect:/anfitrion/mesas";
    }

    @PostMapping("/anfitrion/mesas/{id}/liberar")
    public String liberar(@PathVariable("id") String id, RedirectAttributes ra) {
        Optional<mesa> om = mesaRepositorio.findById(id);
        if (om.isEmpty()) {
            ra.addFlashAttribute("error", "La mesa no existe.");
            return "redirect:/anfitrion/mesas";
        }
        mesa m = om.get();
        if (m.getPedidoActualId() != null) {
            ra.addFlashAttribute("error", "La mesa " + m.getNumero() + " tiene un pedido activo. Debe finalizarse primero.");
            return "redirect:/anfitrion/mesas";
        }
        m.setEstado(mesa.LIBRE);
        mesaRepositorio.save(m);
        ra.addFlashAttribute("mensaje", "La mesa " + m.getNumero() + " quedó libre.");
        return "redirect:/anfitrion/mesas";
    }

    @PostMapping("/anfitrion/reservas/{id}/confirmar")
    public String confirmar(@PathVariable("id") String id, RedirectAttributes ra) {
        return estado(id, reserva.CONFIRMADA, "confirmada", ra);
    }

    @PostMapping("/anfitrion/reservas/{id}/cancelar")
    public String cancelar(@PathVariable("id") String id, RedirectAttributes ra) {
        return estado(id, reserva.CANCELADA, "cancelada", ra);
    }

    private String estado(String id, String nuevo, String texto, RedirectAttributes ra) {
        Optional<reserva> or = reservaRepositorio.findById(id);
        if (or.isEmpty()) {
            ra.addFlashAttribute("error", "La reserva no existe.");
            return "redirect:/anfitrion/mesas";
        }
        reserva r = or.get();
        r.setEstado(nuevo);
        reservaRepositorio.save(r);
        ra.addFlashAttribute("mensaje", "Reserva de " + r.getNombreCliente() + " " + texto + ".");
        return "redirect:/anfitrion/mesas";
    }
}