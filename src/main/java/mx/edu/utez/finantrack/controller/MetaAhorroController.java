package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.service.MetaAhorroService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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
    public String verMetas(Model model) {
        model.addAttribute("metas", metaService.listar());
        return "metas";
    }

    // formulario de "Nueva meta"
    @PostMapping("/metas")
    public String crear(@RequestParam String nombre,
                        @RequestParam(defaultValue = "0") double objetivo,
                        @RequestParam(required = false) LocalDate fechaLimite,
                        RedirectAttributes redirect) {
        String error = metaService.crear(nombre, objetivo, fechaLimite);
        CuentaController.mandarResultado(redirect, error, "Meta creada.");
        return "redirect:/metas";
    }

    // el botón "Abonar" de cada tarjeta; idMeta viene escondido en el form
    @PostMapping("/metas/abonar")
    public String abonar(@RequestParam Long idMeta, @RequestParam(defaultValue = "0") double monto,
                         RedirectAttributes redirect) {
        String error = metaService.abonar(idMeta, monto);
        CuentaController.mandarResultado(redirect, error, "Abono registrado.");
        return "redirect:/metas";
    }
}
