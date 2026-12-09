package mx.edu.utez.finantrack.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Iniciar sesión, crear cuenta y cerrar sesión.
// Estas páginas son públicas (WebConfig las deja pasar sin sesión).
@Controller
public class LoginController {

    private final UsuarioService usuarioService;

    public LoginController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/")
    public String raiz() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String verLogin(HttpSession session) {
        // si ya había entrado no tiene caso mostrarle el login
        if (usuarioService.actual(session) != null) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @PostMapping("/login")
    public String iniciarSesion(@RequestParam(required = false) String correo,
                                @RequestParam(required = false) String contrasena,
                                HttpServletRequest request, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.iniciarSesion(correo, contrasena);
        if (usuario == null) {
            redirect.addFlashAttribute("error", "Correo o contraseña incorrectos.");
            redirect.addFlashAttribute("correo", correo);   // para no tener que escribirlo otra vez
            return "redirect:/login";
        }
        if (!usuario.isActivo()) {
            redirect.addFlashAttribute("error", "Tu cuenta está desactivada. Contacta al administrador.");
            return "redirect:/login";
        }
        // cambiamos el id de la sesión al entrar (evita que alguien "secuestre" una sesión vieja)
        request.getSession(true);
        request.changeSessionId();
        request.getSession().setAttribute(UsuarioService.EN_SESION, usuario.getId());
        redirect.addFlashAttribute("mensaje", "¡Bienvenido(a), " + usuario.getNombreCompleto() + "!");
        return usuario.esAdmin() ? "redirect:/admin" : "redirect:/dashboard";
    }

    @GetMapping("/registro")
    public String verRegistro(Model model) {
        model.addAttribute("monedas", UsuarioService.MONEDAS);
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@RequestParam(required = false) String nombre,
                            @RequestParam(required = false) String correo,
                            @RequestParam(required = false) String contrasena,
                            @RequestParam(required = false) String confirmacion,
                            @RequestParam(required = false) String moneda,
                            RedirectAttributes redirect) {
        String error = usuarioService.registrar(nombre, correo, contrasena, confirmacion, moneda);
        if (error != null) {
            redirect.addFlashAttribute("error", error);
            // regresamos lo que escribió (menos la contraseña) para que no lo pierda
            redirect.addFlashAttribute("nombre", nombre);
            redirect.addFlashAttribute("correo", correo);
            return "redirect:/registro";
        }
        redirect.addFlashAttribute("mensaje", "Cuenta creada. Ya puedes iniciar sesión.");
        redirect.addFlashAttribute("correo", correo);
        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String cerrarSesion(HttpSession session, RedirectAttributes redirect) {
        session.invalidate();
        redirect.addFlashAttribute("mensaje", "Cerraste sesión correctamente.");
        return "redirect:/login";
    }
}
