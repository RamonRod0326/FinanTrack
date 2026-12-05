package mx.edu.utez.finantrack;

import mx.edu.utez.finantrack.model.*;
import mx.edu.utez.finantrack.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

// Datos de prueba para que la app no se vea vacía.
// Al implementar CommandLineRunner, Spring ejecuta run() solito cada vez que arranca.
// Sólo mete los datos si la base está vacía, así no se duplican cada vez que le das Run.
@Component
public class DatosIniciales implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final CuentaRepository cuentaRepository;
    private final TransaccionRepository transaccionRepository;
    private final PresupuestoRepository presupuestoRepository;
    private final MetaAhorroRepository metaRepository;

    public DatosIniciales(CategoriaRepository categoriaRepository, CuentaRepository cuentaRepository,
                          TransaccionRepository transaccionRepository, PresupuestoRepository presupuestoRepository,
                          MetaAhorroRepository metaRepository) {
        this.categoriaRepository = categoriaRepository;
        this.cuentaRepository = cuentaRepository;
        this.transaccionRepository = transaccionRepository;
        this.presupuestoRepository = presupuestoRepository;
        this.metaRepository = metaRepository;
    }

    @Override
    public void run(String... args) {
        // si ya hay categorías es que ya se habían cargado antes
        if (categoriaRepository.count() > 0) {
            return;
        }

        // las categorías que vienen con el sistema

        String[] nombres = {"Alimentación", "Vivienda", "Transporte", "Entretenimiento",
                            "Salud", "Educación", "Salario", "Otro"};
        for (String nombre : nombres) {
            Categoria categoria = new Categoria();
            categoria.setNombre(nombre);
            categoria.setPredefinida(true);
            categoriaRepository.save(categoria);
        }

        // 3 cuentas con su saldo inicial (en total $3,500)
        Cuenta efectivo = crearCuenta("Efectivo", "Efectivo", 500);
        Cuenta debito = crearCuenta("Tarjeta de débito", "Débito", 2000);
        Cuenta ahorro = crearCuenta("Cuenta de ahorro", "Ahorro", 1000);

        // los movimientos del mes; el número es el día
        crearTransaccion("ingreso", "Pago de nómina", 8000, 1, "Salario", debito, null);
        crearTransaccion("gasto", "Renta del departamento", 3500, 1, "Vivienda", debito, null);
        crearTransaccion("gasto", "Despensa en el súper", 1250, 2, "Alimentación", debito, null);
        crearTransaccion("gasto", "Recarga de transporte", 300, 2, "Transporte", efectivo, null);
        crearTransaccion("gasto", "Suscripción de streaming", 299, 3, "Entretenimiento", debito, null);
        crearTransaccion("transferencia", "Ahorro del mes", 1000, 3, null, debito, ahorro);

        crearPresupuesto("Alimentación", 1500);      // 1250 de 1500 = 83 %  -> alerta "Atención"
        crearPresupuesto("Entretenimiento", 250);    // 299 de 250  = 120 % -> alerta "Límite alcanzado"

        // una meta que ya lleva el 25 %
        MetaAhorro meta = new MetaAhorro();
        meta.setNombre("Fondo de emergencia");
        meta.setMontoObjetivo(10000);
        meta.setMontoAcumulado(2500);
        meta.setFechaLimite(LocalDate.now().plusMonths(6));
        metaRepository.save(meta);
    }

    // Métodos chiquitos para no repetir lo mismo muchas veces

    private Cuenta crearCuenta(String nombre, String tipo, double saldoInicial) {
        Cuenta cuenta = new Cuenta();
        cuenta.setNombre(nombre);
        cuenta.setTipo(tipo);
        cuenta.setSaldoInicial(saldoInicial);
        return cuentaRepository.save(cuenta);
    }

    // Las fechas siempre son del mes actual para que cuenten en los presupuestos.
    // Si el día todavía no llega (ej. hoy es 2 y pide el 3) usamos hoy.
    private void crearTransaccion(String tipo, String descripcion, double monto, int dia,
                                  String categoria, Cuenta cuenta, Cuenta destino) {
        LocalDate hoy = LocalDate.now();
        Transaccion t = new Transaccion();
        t.setTipo(tipo);
        t.setDescripcion(descripcion);
        t.setMonto(monto);
        t.setFecha(hoy.withDayOfMonth(Math.min(dia, hoy.getDayOfMonth())));
        t.setCategoria(categoria == null ? null : buscarCategoria(categoria));
        t.setCuenta(cuenta);
        t.setCuentaDestino(destino);
        transaccionRepository.save(t);
    }

    private void crearPresupuesto(String categoria, double limite) {
        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setCategoria(buscarCategoria(categoria));
        presupuesto.setMontoLimite(limite);
        presupuestoRepository.save(presupuesto);
    }

    // Busca una categoría por su nombre (sólo se usa aquí para armar los datos)
    private Categoria buscarCategoria(String nombre) {
        for (Categoria c : categoriaRepository.findAll()) {
            if (c.getNombre().equals(nombre)) {
                return c;
            }
        }
        return null;
    }
}
