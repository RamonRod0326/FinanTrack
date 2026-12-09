package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.model.MetaAhorro;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.seguridad.SesionInterceptor;
import mx.edu.utez.finantrack.service.MetaAhorroService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

// Pantalla de Metas de ahorro: crear metas y abonarles
@Controller
public class MetaAhorroController {

    private final MetaAhorroService metaService;

    public MetaAhorroController(MetaAhorroService metaService) {
        this.metaService = metaService;
    }

    @GetMapping("/metas")
    public String verMetas(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario, Model model) {
        model.addAttribute("metas", metaService.listar(usuario));
        model.addAttribute("manana", LocalDate.now().plusDays(1));   // fecha mínima del calendario
        return "metas";
    }

    // formulario de "Nueva meta"
    @PostMapping("/metas")
    public String crear(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                        @RequestParam(required = false) String nombre,
                        @RequestParam(required = false) Double objetivo,
                        @RequestParam(required = false) LocalDate fechaLimite,
                        RedirectAttributes redirect) {
        String error = metaService.crear(usuario, nombre, objetivo, fechaLimite);
        CuentaController.mandarResultado(redirect, error, "Meta \"" + (nombre == null ? "" : nombre.trim()) + "\" creada.");
        return "redirect:/metas";
    }

    // el botón "Abonar" de cada tarjeta; idMeta viene escondido en el form
    @PostMapping("/metas/abonar")
    public String abonar(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                         @RequestParam(required = false) Long idMeta,
                         @RequestParam(required = false) Double monto,
                         RedirectAttributes redirect) {
        String error = metaService.abonar(usuario, idMeta, monto);
        CuentaController.mandarResultado(redirect, error, "Abono registrado.");
        // si con este abono se completó, felicitamos
        if (error == null) {
            MetaAhorro meta = metaService.buscar(idMeta, usuario);
            if (meta != null && meta.completada()) {
                redirect.addFlashAttribute("mensaje", "¡Felicidades! Completaste la meta \"" + meta.getNombre() + "\".");
            }
        }
        return "redirect:/metas";
    }
}
