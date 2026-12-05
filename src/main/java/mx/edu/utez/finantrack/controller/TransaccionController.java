package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.model.Cuenta;
import mx.edu.utez.finantrack.model.Transaccion;
import mx.edu.utez.finantrack.service.CategoriaService;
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

// Pantallas de Transacciones y de "Nuevo ingreso / gasto".
// Aquí se usan: la lista (ver), la pila (eliminar / deshacer),
// la burbuja (ordenar) y la búsqueda binaria (buscar por monto).
@Controller
public class TransaccionController {

    private final TransaccionService transaccionService;
    private final CuentaService cuentaService;
    private final CategoriaService categoriaService;

    public TransaccionController(TransaccionService transaccionService, CuentaService cuentaService,
                                 CategoriaService categoriaService) {
        this.transaccionService = transaccionService;
        this.cuentaService = cuentaService;
        this.categoriaService = categoriaService;
    }

    // Lista de transacciones. Recibe dos cosas opcionales de la dirección:
    //   /transacciones?orden=monto  -> las ordena con burbuja
    //   /transacciones?monto=300    -> busca ese monto con búsqueda binaria
    @GetMapping("/transacciones")
    public String verTransacciones(@RequestParam(defaultValue = "recientes") String orden,
                                   @RequestParam(required = false) Double monto,
                                   Model model) {
        GestorFinanzas gestor = transaccionService.getGestor();

        // escogemos cómo mostrarlas
        Transaccion[] lista;
        if (orden.equals("monto")) {
            lista = gestor.ordenadasPorMonto();     // burbuja
        } else {
            lista = gestor.listaEnArreglo();        // tal cual está la lista (más nueva primero)
        }

        // si escribieron algo en "Buscar por monto"
        if (monto != null) {
            model.addAttribute("montoBuscado", monto);
            model.addAttribute("encontrada", gestor.buscarPorMonto(monto));   // búsqueda binaria
        }

        model.addAttribute("gestor", gestor);
        model.addAttribute("transacciones", lista);
        model.addAttribute("orden", orden);         // para pintar de azul el botón de orden activo
        return "transacciones";
    }

    // Botón "Eliminar" de cada fila. El id viene en un input escondido (hidden).
    @PostMapping("/transacciones/eliminar")
    public String eliminar(@RequestParam long id) {
        transaccionService.eliminar(id);
        return "redirect:/transacciones";
    }

    // Botón "Deshacer eliminación" (saca de la pila)
    @PostMapping("/transacciones/deshacer")
    public String deshacer() {
        transaccionService.deshacer();
        return "redirect:/transacciones";
    }

    // Muestra el formulario vacío.
    // Le mandamos las cuentas y categorías para llenar los <select>,
    // y la fecha de hoy para que el campo ya venga lleno.
    @GetMapping("/transacciones/nueva")
    public String verFormulario(Model model) {
        model.addAttribute("cuentas", cuentaService.listar());
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("hoy", LocalDate.now());
        return "nueva-transaccion";
    }

    // Cuando le dan "Guardar" al formulario.
    // required = false es para que no truene si algún campo llega vacío;
    // en ese caso llega null y el service regresa el mensaje de error.
    @PostMapping("/transacciones/nueva")
    public String registrar(@RequestParam String tipo, @RequestParam String descripcion,
                            @RequestParam(defaultValue = "0") double monto,
                            @RequestParam(required = false) LocalDate fecha,
                            @RequestParam(required = false) Long idCategoria,
                            @RequestParam(required = false) Long idCuenta,
                            RedirectAttributes redirect) {
        // del formulario sólo llegan los id, aquí buscamos los objetos completos
        Categoria categoria = categoriaService.buscar(idCategoria);
        Cuenta cuenta = cuentaService.buscar(idCuenta);

        String error = transaccionService.registrar(tipo, descripcion, monto, fecha, categoria, cuenta);
        if (error != null) {
            // algo estaba mal: regresamos al formulario con el mensaje en rojo
            redirect.addFlashAttribute("error", error);
            return "redirect:/transacciones/nueva";
        }
        redirect.addFlashAttribute("mensaje", "Transacción registrada.");
        return "redirect:/transacciones";
    }
}
