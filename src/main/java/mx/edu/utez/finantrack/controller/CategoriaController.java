package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.seguridad.SesionInterceptor;
import mx.edu.utez.finantrack.service.CategoriaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Pantalla de Categorías.
// El ADMIN administra las categorías base; el USUARIO ve las base y agrega las suyas.
@Controller
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping("/categorias")
    public String verCategorias(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario, Model model) {
        model.addAttribute("categorias", categoriaService.listar(usuario));
        model.addAttribute("servicio", categoriaService);   // para preguntar si cada una se puede editar
        return "categorias";
    }

    @PostMapping("/categorias")
    public String crear(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                        @RequestParam(required = false) String nombre,
                        @RequestParam(required = false) String tipo,
                        RedirectAttributes redirect) {
        String error = categoriaService.crear(usuario, nombre, tipo);
        CuentaController.mandarResultado(redirect, error, "Categoría \"" + (nombre == null ? "" : nombre.trim()) + "\" creada.");
        return "redirect:/categorias";
    }

    @PostMapping("/categorias/editar")
    public String editar(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                         @RequestParam(required = false) Long id,
                         @RequestParam(required = false) String nombre,
                         RedirectAttributes redirect) {
        String error = categoriaService.editar(usuario, id, nombre);
        CuentaController.mandarResultado(redirect, error, "Categoría actualizada.");
        return "redirect:/categorias";
    }

    @PostMapping("/categorias/eliminar")
    public String eliminar(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                           @RequestParam(required = false) Long id,
                           RedirectAttributes redirect) {
        String error = categoriaService.eliminar(usuario, id);
        CuentaController.mandarResultado(redirect, error, "Categoría eliminada.");
        return "redirect:/categorias";
    }
}
