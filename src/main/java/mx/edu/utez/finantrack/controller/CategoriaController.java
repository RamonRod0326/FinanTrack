package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.service.CategoriaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Pantalla de Categorías: ver la lista y agregar una nueva
@Controller
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping("/categorias")
    public String verCategorias(Model model) {
        model.addAttribute("categorias", categoriaService.listar());
        return "categorias";
    }

    @PostMapping("/categorias")
    public String crear(@RequestParam String nombre, RedirectAttributes redirect) {
        String error = categoriaService.crear(nombre);
        CuentaController.mandarResultado(redirect, error, "Categoría creada.");
        return "redirect:/categorias";
    }
}
