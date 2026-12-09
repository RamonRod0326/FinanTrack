package mx.edu.utez.finantrack.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.seguridad.SesionInterceptor;
import mx.edu.utez.finantrack.service.TransaccionService;
import mx.edu.utez.finantrack.service.Validaciones;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.net.URI;

// @ControllerAdvice = código que aplica a TODOS los controllers.
//  1) @ModelAttribute: manda a todas las páginas el usuario que entró y cuántas
//     alertas tiene pendientes (para el menú).
//  2) @ExceptionHandler: si un formulario manda texto donde va un número o una fecha
//     inválida, en lugar de la pantalla blanca de error regresamos a la misma página
//     con un mensaje en rojo.
@ControllerAdvice
public class ControllerGlobal {

    private final TransaccionService transaccionService;

    public ControllerGlobal(TransaccionService transaccionService) {
        this.transaccionService = transaccionService;
    }

    private static final Validaciones.Limites LIMITES = new Validaciones.Limites();

    @ModelAttribute
    public void datosDelMenu(HttpServletRequest request, org.springframework.ui.Model model) {
        model.addAttribute("lim", LIMITES);
        Object usuario = request.getAttribute(SesionInterceptor.USUARIO_ACTUAL);
        if (usuario instanceof Usuario u) {
            model.addAttribute("usuarioActual", u);
            // el monto máximo que se puede escribir, según su moneda (para el max de los inputs)
            model.addAttribute("montoMax", Validaciones.montoMaximo(u.getMonedaPreferida()));
            if (!u.esAdmin()) {
                model.addAttribute("alertasPendientes", transaccionService.getGestor(u).totalAlertas());
            }
        }
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public String datoInvalido(HttpServletRequest request, HttpServletResponse response) {
        String destino = paginaAnterior(request);
        FlashMap flash = new FlashMap();
        flash.put("error", "Revisa los datos: algún campo está vacío o tiene un formato inválido.");
        flash.setTargetRequestPath(destino);
        RequestContextUtils.getFlashMapManager(request).saveOutputFlashMap(flash, request, response);
        return "redirect:" + destino;
    }

    // De la página de donde vino (sólo la ruta, sin el dominio, para no mandar
    // a nadie a otro sitio). Si no se sabe, al Inicio.
    private String paginaAnterior(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer != null) {
            try {
                String ruta = URI.create(referer).getPath();
                if (ruta != null && ruta.startsWith("/") && !ruta.startsWith("//")) {
                    return ruta;
                }
            } catch (IllegalArgumentException e) {
                // referer mal formado: usamos el Inicio
            }
        }
        return "/dashboard";
    }
}
