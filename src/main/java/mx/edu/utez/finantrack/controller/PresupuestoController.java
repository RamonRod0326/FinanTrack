package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.seguridad.SesionInterceptor;
import mx.edu.utez.finantrack.service.CategoriaService;
import mx.edu.utez.finantrack.service.PresupuestoService;
import mx.edu.utez.finantrack.service.TransaccionService;
import mx.edu.utez.finantrack.tad.GestorFinanzas;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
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
    public String verPresupuestos(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario, Model model) {
        // el HTML usa gestor.gastoDelMes(...) para la barrita de avance
        model.addAttribute("gestor", transaccionService.getGestor(usuario));
        model.addAttribute("presupuestos", presupuestoService.listar(usuario));
        // sólo categorías de gasto (no tiene sentido un límite para "Salario")
        model.addAttribute("categorias", categoriaService.listar(usuario, CategoriaService.GASTO));
        return "presupuestos";
    }

    @PostMapping("/presupuestos")
    public String guardar(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                          @RequestParam(required = false) Long idCategoria,
                          @RequestParam(required = false) Double limite,
                          RedirectAttributes redirect) {
        Categoria categoria = categoriaService.buscar(idCategoria, usuario);
        String error = presupuestoService.guardar(usuario, categoria, limite);
        CuentaController.mandarResultado(redirect, error, "Presupuesto guardado.");
        // si con el nuevo límite ya vamos en 80 % o más, avisamos de una vez
        if (error == null) {
            GestorFinanzas gestor = transaccionService.getGestor(usuario);
            if (presupuestoService.revisarCategoria(gestor, usuario, categoria)) {
                redirect.addFlashAttribute("aviso", gestor.verUltimaAlerta());
            }
        }
        return "redirect:/presupuestos";
    }

    @PostMapping("/presupuestos/eliminar")
    public String eliminar(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                           @RequestParam(required = false) Long id,
                           RedirectAttributes redirect) {
        String error = presupuestoService.eliminar(usuario, id);
        CuentaController.mandarResultado(redirect, error, "Presupuesto eliminado.");
        return "redirect:/presupuestos";
    }
}
