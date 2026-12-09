package mx.edu.utez.finantrack.seguridad;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.service.UsuarioService;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.io.IOException;

// Se ejecuta ANTES de cada controller (lo registra WebConfig).
// Es el "guardia de la puerta":
//   1) si no has iniciado sesión te manda al login
//   2) si el admin te desactivó, te saca
//   3) un USUARIO no puede entrar a /admin
//   4) el ADMIN sólo usa su panel, categorías y su perfil
// Si todo está bien deja al usuario en request.getAttribute("usuarioActual")
// para que los controllers lo usen con @RequestAttribute.
@Component
public class SesionInterceptor implements HandlerInterceptor {

    public static final String USUARIO_ACTUAL = "usuarioActual";

    private final UsuarioService usuarioService;

    public SesionInterceptor(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession();
        Usuario usuario = usuarioService.actual(session);

        if (usuario == null) {
            response.sendRedirect("/login");
            return false;
        }
        if (!usuario.isActivo()) {
            session.invalidate();
            redirigirConMensaje(request, response, "/login", "Tu cuenta fue desactivada. Contacta al administrador.");
            return false;
        }

        String ruta = request.getRequestURI();
        if (usuario.esAdmin()) {
            boolean permitida = ruta.startsWith("/admin") || ruta.startsWith("/categorias")
                    || ruta.startsWith("/perfil") || ruta.equals("/logout");
            if (!permitida) {
                response.sendRedirect("/admin");
                return false;
            }
        } else if (ruta.startsWith("/admin")) {
            redirigirConMensaje(request, response, "/dashboard", "No tienes permiso para entrar a esa página.");
            return false;
        }

        request.setAttribute(USUARIO_ACTUAL, usuario);
        return true;
    }

    // Igual que redirect.addFlashAttribute("error", ...) pero desde aquí
    private void redirigirConMensaje(HttpServletRequest request, HttpServletResponse response,
                                     String destino, String mensaje) throws IOException {
        FlashMap flash = new FlashMap();
        flash.put("error", mensaje);
        flash.setTargetRequestPath(destino);
        RequestContextUtils.getFlashMapManager(request).saveOutputFlashMap(flash, request, response);
        response.sendRedirect(destino);
    }
}
