package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.seguridad.SesionInterceptor;
import mx.edu.utez.finantrack.service.CategoriaService;
import mx.edu.utez.finantrack.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Panel del ADMINISTRADOR: resumen del sistema y administración de usuarios y roles.
// El SesionInterceptor ya se aseguró de que sólo un ADMIN llegue aquí.
@Controller
public class AdminController {

    private final UsuarioService usuarioService;
    private final CategoriaService categoriaService;

    public AdminController(UsuarioService usuarioService, CategoriaService categoriaService) {
        this.usuarioService = usuarioService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/admin")
    public String panel(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario admin, Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("totalAdmins", usuarioService.contarAdmins());
        model.addAttribute("totalUsuarios", usuarioService.contarUsuarios());
        model.addAttribute("totalCategorias", categoriaService.listar(admin).size());
        return "admin";
    }

    @PostMapping("/admin/usuarios/rol")
    public String cambiarRol(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario admin,
                             @RequestParam(required = false) String id, RedirectAttributes redirect) {
        String error = usuarioService.cambiarRol(admin, id);
        CuentaController.mandarResultado(redirect, error, "Rol actualizado.");
        return "redirect:/admin";
    }

    @PostMapping("/admin/usuarios/activo")
    public String cambiarActivo(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario admin,
                                @RequestParam(required = false) String id, RedirectAttributes redirect) {
        String error = usuarioService.cambiarActivo(admin, id);
        CuentaController.mandarResultado(redirect, error, "Estado del usuario actualizado.");
        return "redirect:/admin";
    }
}
