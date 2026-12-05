package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.model.Cuenta;
import mx.edu.utez.finantrack.service.CuentaService;
import mx.edu.utez.finantrack.service.TransaccionService;
import mx.edu.utez.finantrack.tad.GestorFinanzas;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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
    public String verTransferencias(Model model) {
        GestorFinanzas gestor = transaccionService.getGestor();
        model.addAttribute("gestor", gestor);                        // para mostrar el saldo en el select
        model.addAttribute("cuentas", cuentaService.listar());
        model.addAttribute("transacciones", gestor.listaEnArreglo()); // el HTML sólo pinta las de tipo transferencia
        model.addAttribute("hoy", LocalDate.now());
        return "transferencias";
    }

    @PostMapping("/transferencias")
    public String transferir(@RequestParam String descripcion,
                             @RequestParam(defaultValue = "0") double monto,
                             @RequestParam(required = false) LocalDate fecha,
                             @RequestParam(required = false) Long idOrigen,
                             @RequestParam(required = false) Long idDestino,
                             RedirectAttributes redirect) {
        Cuenta origen = cuentaService.buscar(idOrigen);
        Cuenta destino = cuentaService.buscar(idDestino);

        String error = transaccionService.transferir(descripcion, monto, fecha, origen, destino);
        CuentaController.mandarResultado(redirect, error, "Transferencia realizada.");
        return "redirect:/transferencias";
    }
}
