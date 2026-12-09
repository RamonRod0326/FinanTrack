package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.seguridad.SesionInterceptor;
import mx.edu.utez.finantrack.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Mi perfil: cambiar nombre, moneda y contraseña (lo pueden usar el usuario y el admin)
@Controller
public class PerfilController {

    private final UsuarioService usuarioService;

    public PerfilController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/perfil")
    public String verPerfil(Model model) {
        model.addAttribute("monedas", UsuarioService.MONEDAS);
        return "perfil";
    }

    // @RequestAttribute toma el usuario que dejó el SesionInterceptor
    @PostMapping("/perfil")
    public String actualizar(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                             @RequestParam(required = false) String nombre,
                             @RequestParam(required = false) String moneda,
                             RedirectAttributes redirect) {
        String error = usuarioService.actualizarPerfil(usuario, nombre, moneda);
        CuentaController.mandarResultado(redirect, error, "Perfil actualizado.");
        return "redirect:/perfil";
    }

    @PostMapping("/perfil/contrasena")
    public String cambiarContrasena(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                                    @RequestParam(required = false) String actual,
                                    @RequestParam(required = false) String nueva,
                                    @RequestParam(required = false) String confirmacion,
                                    RedirectAttributes redirect) {
        String error = usuarioService.cambiarContrasena(usuario, actual, nueva, confirmacion);
        CuentaController.mandarResultado(redirect, error, "Contraseña actualizada.");
        return "redirect:/perfil";
    }
}
