package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.service.TransaccionService;
import mx.edu.utez.finantrack.tad.GestorFinanzas;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Pantalla de Estructuras de datos.
// Sólo sirve para enseñar cómo van la lista, la pila y la cola en este momento,
// por eso nada más tiene un GET.
@Controller
public class EstructurasController {

    private final TransaccionService transaccionService;

    public EstructurasController(TransaccionService transaccionService) {
        this.transaccionService = transaccionService;
    }

    @GetMapping("/estructuras")
    public String verEstructuras(Model model) {
        GestorFinanzas gestor = transaccionService.getGestor();
        // pasamos cada estructura como arreglo para que el HTML las dibuje
        model.addAttribute("lista", gestor.listaEnArreglo());
        model.addAttribute("pila", gestor.pilaEnArreglo());
        model.addAttribute("cola", gestor.colaEnArreglo());
        return "estructuras";
    }
}
