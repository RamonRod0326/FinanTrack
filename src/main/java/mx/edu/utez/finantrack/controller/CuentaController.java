package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.service.CuentaService;
import mx.edu.utez.finantrack.service.TransaccionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Pantalla de Cuentas: ver las cuentas y crear nuevas
@Controller
public class CuentaController {

    private final CuentaService cuentaService;
    private final TransaccionService transaccionService;

    public CuentaController(CuentaService cuentaService, TransaccionService transaccionService) {
        this.cuentaService = cuentaService;
        this.transaccionService = transaccionService;
    }

    @GetMapping("/cuentas")
    public String verCuentas(Model model) {
        // mandamos el gestor porque el HTML le pide el saldo actual de cada cuenta
        model.addAttribute("gestor", transaccionService.getGestor());
        model.addAttribute("cuentas", cuentaService.listar());
        return "cuentas";
    }

    // @PostMapping = cuando le dan "Guardar cuenta" al formulario.
    // Cada @RequestParam es un input del form; tiene que llamarse igual que su "name".
    @PostMapping("/cuentas")
    public String crear(@RequestParam String nombre, @RequestParam String tipo,
                        @RequestParam(defaultValue = "0") double saldoInicial,
                        RedirectAttributes redirect) {
        String error = cuentaService.crear(nombre, tipo, saldoInicial);
        mandarResultado(redirect, error, "Cuenta creada.");
        return "redirect:/cuentas";
    }

    // Deja un mensajito (verde si salió bien, rojo si hubo error) para la
    // siguiente página. El flash attribute sólo dura una vez, si recargas ya no sale.
    // Es static para que los otros controllers también lo puedan usar.
    static void mandarResultado(RedirectAttributes redirect, String error, String exito) {
        if (error != null) {
            redirect.addFlashAttribute("error", error);
        } else {
            redirect.addFlashAttribute("mensaje", exito);
        }
    }
}
