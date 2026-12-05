package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.service.CategoriaService;
import mx.edu.utez.finantrack.service.PresupuestoService;
import mx.edu.utez.finantrack.service.TransaccionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Pantalla de Presupuestos: ver cuánto llevas gastado de cada uno y definir nuevos
@Controller
public class PresupuestoController {

    private final PresupuestoService presupuestoService;
    private final CategoriaService categoriaService;
    private final TransaccionService transaccionService;

    public PresupuestoController(PresupuestoService presupuestoService, CategoriaService categoriaService,
                                 TransaccionService transaccionService) {
        this.presupuestoService = presupuestoService;
        this.categoriaService = categoriaService;
        this.transaccionService = transaccionService;
    }

    @GetMapping("/presupuestos")
    public String verPresupuestos(Model model) {
        // el HTML usa gestor.gastoDelMes(...) para la barrita de avance
        model.addAttribute("gestor", transaccionService.getGestor());
        model.addAttribute("presupuestos", presupuestoService.listar());
        model.addAttribute("categorias", categoriaService.listar());
        return "presupuestos";
    }

    @PostMapping("/presupuestos")
    public String guardar(@RequestParam(required = false) Long idCategoria,
                          @RequestParam(defaultValue = "0") double limite,
                          RedirectAttributes redirect) {
        Categoria categoria = categoriaService.buscar(idCategoria);
        String error = presupuestoService.guardar(categoria, limite);
        CuentaController.mandarResultado(redirect, error, "Presupuesto guardado.");
        return "redirect:/presupuestos";
    }
}
