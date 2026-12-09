package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.model.Cuenta;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.seguridad.SesionInterceptor;
import mx.edu.utez.finantrack.service.CuentaService;
import mx.edu.utez.finantrack.service.TransaccionService;
import mx.edu.utez.finantrack.tad.GestorFinanzas;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// Pantalla de Inicio (el resumen).
// Un @Controller recibe lo que pide el navegador y decide qué página mostrar.
@Controller
public class DashboardController {

    private final CuentaService cuentaService;
    private final TransaccionService transaccionService;

    // igual que en los services, Spring nos pasa lo que necesitamos
    public DashboardController(CuentaService cuentaService, TransaccionService transaccionService) {
        this.cuentaService = cuentaService;
        this.transaccionService = transaccionService;
    }

    // @GetMapping = cuando el navegador pide /dashboard se ejecuta este método.
    // @RequestAttribute = el usuario que inició sesión (lo deja el SesionInterceptor)
    @GetMapping("/dashboard")
    public String dashboard(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario, Model model) {
        GestorFinanzas gestor = transaccionService.getGestor(usuario);

        // el saldo total es la suma del saldo de todas las cuentas
        List<Cuenta> cuentas = cuentaService.listar(usuario);
        double saldoTotal = 0;
        for (Cuenta cuenta : cuentas) {
            saldoTotal = saldoTotal + gestor.saldoDeCuenta(cuenta);
        }

        // Model es como una mochila: lo que metamos aquí lo puede usar el HTML
        // con ${nombre}. Ej. ${saldoTotal}, ${cuentas}...
        model.addAttribute("gestor", gestor);
        model.addAttribute("cuentas", cuentas);
        model.addAttribute("saldoTotal", saldoTotal);
        model.addAttribute("ingresos", gestor.sumar("ingreso"));
        model.addAttribute("gastos", gestor.sumar("gasto"));

        // regresamos el nombre del HTML (templates/dashboard.html) sin el .html
        return "dashboard";
    }

    // Botón "Marcar como vista": saca la alerta del frente de la cola
    @PostMapping("/alertas/atender")
    public String atenderAlerta(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                                RedirectAttributes redirect) {
        String atendida = transaccionService.getGestor(usuario).atenderAlerta();
        if (atendida != null) {
            redirect.addFlashAttribute("mensaje", "Alerta marcada como vista.");
        }
        // redirect = que el navegador vuelva a pedir el Inicio ya actualizado
        return "redirect:/dashboard";
    }
}
