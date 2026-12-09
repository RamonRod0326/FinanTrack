package mx.edu.utez.finantrack.controller;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.model.Cuenta;
import mx.edu.utez.finantrack.model.Transaccion;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.seguridad.SesionInterceptor;
import mx.edu.utez.finantrack.service.CategoriaService;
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
    public String verTransacciones(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                                   @RequestParam(defaultValue = "recientes") String orden,
                                   @RequestParam(required = false) Double monto,
                                   Model model) {
        GestorFinanzas gestor = transaccionService.getGestor(usuario);

        // escogemos cómo mostrarlas
        Transaccion[] lista;
        if (orden.equals("monto")) {
            lista = gestor.ordenadasPorMonto();     // burbuja
        } else {
            orden = "recientes";
            lista = gestor.listaEnArreglo();        // tal cual está la lista (más nueva primero)
        }

        // si escribieron algo en "Buscar por monto"
        if (monto != null) {
            model.addAttribute("montoBuscado", monto);
            model.addAttribute("encontradas", gestor.buscarPorMonto(monto));   // búsqueda binaria
        }

        model.addAttribute("gestor", gestor);
        model.addAttribute("transacciones", lista);
        model.addAttribute("orden", orden);         // para pintar de azul el botón de orden activo
        return "transacciones";
    }

    // Botón "Eliminar" de cada fila. El id viene en un input escondido (hidden).
    @PostMapping("/transacciones/eliminar")
    public String eliminar(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                           @RequestParam(required = false) Long id, RedirectAttributes redirect) {
        String error = transaccionService.eliminar(usuario, id);
        CuentaController.mandarResultado(redirect, error, "Movimiento eliminado. Puedes recuperarlo con \"Deshacer eliminación\".");
        return "redirect:/transacciones";
    }

    // Botón "Deshacer eliminación" (saca de la pila)
    @PostMapping("/transacciones/deshacer")
    public String deshacer(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                           RedirectAttributes redirect) {
        String error = transaccionService.deshacer(usuario);
        CuentaController.mandarResultado(redirect, error, "Movimiento recuperado.");
        return "redirect:/transacciones";
    }

    // Muestra el formulario vacío.
    // Le mandamos las cuentas y categorías para llenar los <select>,
    // y la fecha de hoy para que el campo ya venga lleno.
    @GetMapping("/transacciones/nueva")
    public String verFormulario(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario, Model model) {
        model.addAttribute("gestor", transaccionService.getGestor(usuario));   // para mostrar el saldo de cada cuenta
        model.addAttribute("cuentas", cuentaService.listar(usuario));
        model.addAttribute("categoriasGasto", categoriaService.listar(usuario, CategoriaService.GASTO));
        model.addAttribute("categoriasIngreso", categoriaService.listar(usuario, CategoriaService.INGRESO));
        model.addAttribute("hoy", LocalDate.now());
        return "nueva-transaccion";
    }

    // Cuando le dan "Guardar" al formulario.
    // required = false es para que no truene si algún campo llega vacío;
    // en ese caso llega null y el service regresa el mensaje de error.
    @PostMapping("/transacciones/nueva")
    public String registrar(@RequestAttribute(SesionInterceptor.USUARIO_ACTUAL) Usuario usuario,
                            @RequestParam(required = false) String tipo,
                            @RequestParam(required = false) String descripcion,
                            @RequestParam(required = false) Double monto,
                            @RequestParam(required = false) LocalDate fecha,
                            @RequestParam(required = false) Long idCategoria,
                            @RequestParam(required = false) Long idCuenta,
                            RedirectAttributes redirect) {
        // del formulario sólo llegan los id, aquí buscamos los objetos completos (sólo si son del usuario)
        Categoria categoria = categoriaService.buscar(idCategoria, usuario);
        Cuenta cuenta = cuentaService.buscar(idCuenta, usuario);

        GestorFinanzas gestor = transaccionService.getGestor(usuario);
        int alertasAntes = gestor.totalAlertas();

        String error = transaccionService.registrar(usuario, tipo, descripcion, monto, fecha, categoria, cuenta);
        if (error != null) {
            // algo estaba mal: regresamos al formulario con el mensaje en rojo
            // y con lo que ya había escrito para que no lo pierda
            redirect.addFlashAttribute("error", error);
            redirect.addFlashAttribute("anterior", new Formulario(tipo, descripcion, monto, fecha, idCategoria, idCuenta));
            return "redirect:/transacciones/nueva";
        }
        redirect.addFlashAttribute("mensaje", ("ingreso".equals(tipo) ? "Ingreso" : "Gasto") + " registrado correctamente.");
        // si este gasto hizo que se pasara del 80 % o 100 % del presupuesto, avisamos de inmediato
        if (gestor.totalAlertas() > alertasAntes) {
            redirect.addFlashAttribute("aviso", gestor.verUltimaAlerta());
        }
        return "redirect:/transacciones";
    }

    // Lo que el usuario había escrito, para volver a llenar el formulario si hubo error
    public static class Formulario {
        private final String tipo;
        private final String descripcion;
        private final Double monto;
        private final LocalDate fecha;
        private final Long idCategoria;
        private final Long idCuenta;

        public Formulario(String tipo, String descripcion, Double monto, LocalDate fecha,
                          Long idCategoria, Long idCuenta) {
            this.tipo = tipo;
            this.descripcion = descripcion;
            this.monto = monto;
            this.fecha = fecha;
            this.idCategoria = idCategoria;
            this.idCuenta = idCuenta;
        }

        public String getTipo() { return tipo; }
        public String getDescripcion() { return descripcion; }
        public Double getMonto() { return monto; }
        public LocalDate getFecha() { return fecha; }
        public Long getIdCategoria() { return idCategoria; }
        public Long getIdCuenta() { return idCuenta; }
    }
}
