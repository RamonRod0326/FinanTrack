package mx.edu.utez.finantrack;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.model.Cuenta;
import mx.edu.utez.finantrack.model.MetaAhorro;
import mx.edu.utez.finantrack.model.Presupuesto;
import mx.edu.utez.finantrack.model.Transaccion;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.repository.CategoriaRepository;
import mx.edu.utez.finantrack.repository.CuentaRepository;
import mx.edu.utez.finantrack.repository.MetaAhorroRepository;
import mx.edu.utez.finantrack.repository.PresupuestoRepository;
import mx.edu.utez.finantrack.repository.TransaccionRepository;
import mx.edu.utez.finantrack.repository.UsuarioRepository;
import mx.edu.utez.finantrack.service.CategoriaService;
import mx.edu.utez.finantrack.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

// Datos de arranque. Al implementar CommandLineRunner, Spring ejecuta run() solito cada vez que arranca.
// Todo revisa antes si ya existe, así no se duplica nada cada vez que le das Run.
//   1) categorías base (con su tipo gasto / ingreso)
//   2) un ADMIN y un usuario de prueba (sus contraseñas están en el README)
//   3) si la base ya tenía cuentas/metas/presupuestos de antes de que hubiera usuarios,
//      se los asigna al usuario de prueba para que no se pierdan
//   4) si la base está vacía, le pone datos de ejemplo al usuario de prueba
@Component
public class DatosIniciales implements CommandLineRunner {

    public static final String CORREO_ADMIN = "admin@finantrack.com";
    public static final String CORREO_DEMO = "demo@finantrack.com";

    private final CategoriaRepository categoriaRepository;
    private final CuentaRepository cuentaRepository;
    private final TransaccionRepository transaccionRepository;
    private final PresupuestoRepository presupuestoRepository;
    private final MetaAhorroRepository metaRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    public DatosIniciales(CategoriaRepository categoriaRepository, CuentaRepository cuentaRepository,
                          TransaccionRepository transaccionRepository, PresupuestoRepository presupuestoRepository,
                          MetaAhorroRepository metaRepository, UsuarioRepository usuarioRepository,
                          UsuarioService usuarioService) {
        this.categoriaRepository = categoriaRepository;
        this.cuentaRepository = cuentaRepository;
        this.transaccionRepository = transaccionRepository;
        this.presupuestoRepository = presupuestoRepository;
        this.metaRepository = metaRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
    }

    @Override
    public void run(String... args) {
        boolean baseVacia = cuentaRepository.count() == 0 && usuarioRepository.count() == 0;

        crearCategoriasBase();

        if (usuarioRepository.countByRol(Usuario.ROL_ADMIN) == 0) {
            usuarioService.crear("Administrador FinanTrack", CORREO_ADMIN, "Admin2026", "MXN", Usuario.ROL_ADMIN);
        }

        Usuario demo = usuarioRepository.findByCorreoIgnoreCase(CORREO_DEMO);
        if (demo == null) {
            demo = usuarioService.crear("Usuario de Prueba", CORREO_DEMO, "Demo2026", "MXN", Usuario.ROL_USUARIO);
        }

        asignarRegistrosSinDueno(demo);

        if (baseVacia) {
            crearEjemplo(demo);
        }
    }

    // ---------------- 1) Categorías ----------------

    private void crearCategoriasBase() {
        String[] gastos = {"Alimentación", "Vivienda", "Transporte", "Entretenimiento", "Salud", "Educación", "Otro"};
        String[] ingresos = {"Salario", "Otros ingresos"};
        for (String nombre : gastos) {
            crearCategoriaSiNoExiste(nombre, CategoriaService.GASTO);
        }
        for (String nombre : ingresos) {
            crearCategoriaSiNoExiste(nombre, CategoriaService.INGRESO);
        }
        // las que venían de antes no tenían tipo: "Salario" es ingreso, las demás gasto
        for (Categoria c : categoriaRepository.findAll()) {
            if (c.getTipo() == null) {
                boolean esIngreso = c.getNombre().equalsIgnoreCase("Salario") || c.getNombre().equalsIgnoreCase("Otros ingresos");
                c.setTipo(esIngreso ? CategoriaService.INGRESO : CategoriaService.GASTO);
                categoriaRepository.save(c);
            }
        }
    }

    private void crearCategoriaSiNoExiste(String nombre, String tipo) {
        for (Categoria c : categoriaRepository.findByUsuarioIsNullOrderByNombre()) {
            if (c.getNombre().equalsIgnoreCase(nombre)) {
                return;
            }
        }
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setTipo(tipo);
        categoria.setPredefinida(true);
        categoriaRepository.save(categoria);
    }

    // ---------------- 3) Registros viejos sin dueño ----------------

    private void asignarRegistrosSinDueno(Usuario demo) {
        for (Cuenta c : cuentaRepository.findByUsuarioIsNull()) {
            c.setUsuario(demo);
            cuentaRepository.save(c);
        }
        for (MetaAhorro m : metaRepository.findByUsuarioIsNull()) {
            m.setUsuario(demo);
            metaRepository.save(m);
        }
        for (Presupuesto p : presupuestoRepository.findByUsuarioIsNull()) {
            p.setUsuario(demo);
            presupuestoRepository.save(p);
        }
        // las categorías que había agregado alguien (no predefinidas) pasan a ser del usuario de prueba
        List<Categoria> categorias = categoriaRepository.findAll();
        for (Categoria c : categorias) {
            if (!c.isPredefinida() && c.getUsuario() == null) {
                c.setUsuario(demo);
                categoriaRepository.save(c);
            }
        }
    }

    // ---------------- 4) Ejemplo para una base nueva ----------------

    private void crearEjemplo(Usuario demo) {
        // 3 cuentas con su saldo inicial (en total $3,500)
        Cuenta efectivo = crearCuenta(demo, "Efectivo", "Efectivo", 500);
        Cuenta debito = crearCuenta(demo, "Tarjeta de débito", "Débito", 2000);
        Cuenta ahorro = crearCuenta(demo, "Cuenta de ahorro", "Ahorro", 1000);

        // los movimientos del mes; el número es el día
        crearTransaccion("ingreso", "Pago de nómina", 8000, 1, "Salario", debito, null);
        crearTransaccion("gasto", "Renta del departamento", 3500, 1, "Vivienda", debito, null);
        crearTransaccion("gasto", "Despensa en el súper", 1250, 2, "Alimentación", debito, null);
        crearTransaccion("gasto", "Recarga de transporte", 300, 2, "Transporte", efectivo, null);
        crearTransaccion("gasto", "Suscripción de streaming", 299, 3, "Entretenimiento", debito, null);
        crearTransaccion("transferencia", "Ahorro del mes", 1000, 3, null, debito, ahorro);

        crearPresupuesto(demo, "Alimentación", 1500);      // 1250 de 1500 = 83 %  -> alerta "Atención"
        crearPresupuesto(demo, "Entretenimiento", 250);    // 299 de 250  = 120 % -> alerta "Límite alcanzado"

        // una meta que ya lleva el 25 %
        MetaAhorro meta = new MetaAhorro();
        meta.setNombre("Fondo de emergencia");
        meta.setMontoObjetivo(10000);
        meta.setMontoAcumulado(2500);
        meta.setFechaLimite(LocalDate.now().plusMonths(6));
        meta.setUsuario(demo);
        metaRepository.save(meta);
    }

    private Cuenta crearCuenta(Usuario usuario, String nombre, String tipo, double saldoInicial) {
        Cuenta cuenta = new Cuenta();
        cuenta.setNombre(nombre);
        cuenta.setTipo(tipo);
        cuenta.setSaldoInicial(saldoInicial);
        cuenta.setUsuario(usuario);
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

    private void crearPresupuesto(Usuario usuario, String categoria, double limite) {
        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setCategoria(buscarCategoria(categoria));
        presupuesto.setMontoLimite(limite);
        presupuesto.setUsuario(usuario);
        presupuestoRepository.save(presupuesto);
    }

    // Busca una categoría base por su nombre (sólo se usa aquí para armar los datos)
    private Categoria buscarCategoria(String nombre) {
        for (Categoria c : categoriaRepository.findByUsuarioIsNullOrderByNombre()) {
            if (c.getNombre().equals(nombre)) {
                return c;
            }
        }
        return null;
    }
}
