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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

// Pantalla de Transferencias: pasar dinero de una cuenta a otra
@Controller
public class TransferenciaController {

    private final TransaccionService transaccionService;
    private final CuentaService cuentaService;

    public TransferenciaController(TransaccionService transaccionService, CuentaService cuentaService) {
        this.transaccionService = transaccionService;
        this.cuentaService = cuentaService;
    }

    @GetMapping("/transferencias")
    public String verTransferencias(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario, Model model) {
        GestorFinanzas gestor = transaccionService.getGestor(usuario);
        model.addAttribute("gestor", gestor);                        // para mostrar el saldo en el select
        model.addAttribute("cuentas", cuentaService.listar(usuario));
        model.addAttribute("transacciones", gestor.listaEnArreglo()); // el HTML sólo pinta las de tipo transferencia
        model.addAttribute("hoy", LocalDate.now());
        return "transferencias";
    }

    @PostMapping("/transferencias")
    public String transferir(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                             @RequestParam(required = false) String descripcion,
                             @RequestParam(required = false) Double monto,
                             @RequestParam(required = false) LocalDate fecha,
                             @RequestParam(required = false) Long idOrigen,
                             @RequestParam(required = false) Long idDestino,
                             RedirectAttributes redirect) {
        // buscar(id, usuario) regresa null si la cuenta no es suya
        Cuenta origen = cuentaService.buscar(idOrigen, usuario);
        Cuenta destino = cuentaService.buscar(idDestino, usuario);
        String error = transaccionService.transferir(usuario, descripcion, monto, fecha, origen, destino);
        CuentaController.mandarResultado(redirect, error, "Transferencia realizada.");
        return "redirect:/transferencias";
    }
}
