package mx.edu.utez.finantrack.service;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.model.Presupuesto;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.repository.PresupuestoRepository;
import mx.edu.utez.finantrack.tad.GestorFinanzas;
import org.springframework.stereotype.Service;

import java.util.List;

// Presupuestos por categoría y las alertas cuando se van acabando.
// Aquí es donde se meten cosas a la COLA de alertas.
@Service
public class PresupuestoService {

    private final PresupuestoRepository presupuestoRepository;

    public PresupuestoService(PresupuestoRepository presupuestoRepository) {
        this.presupuestoRepository = presupuestoRepository;
    }

    public List<Presupuesto> listar(Usuario usuario) {
        return presupuestoRepository.findByUsuario(usuario);
    }

    // Guarda el presupuesto de una categoría.
    // Si esa categoría ya tenía uno, no hacemos otro: sólo le cambiamos el límite.
    public String guardar(Usuario usuario, Categoria categoria, Double limite) {
        if (categoria == null) {
            return "Selecciona una categoría.";
        }
        if (!CategoriaService.GASTO.equals(categoria.getTipo())) {
            return "Los presupuestos sólo se pueden poner a categorías de gasto.";
        }
        String error = Validaciones.monto(limite, "el límite mensual", usuario.getMonedaPreferida());
        if (error != null) {
            return error;
        }
        Presupuesto presupuesto = presupuestoRepository.findByUsuarioAndCategoria(usuario, categoria);
        if (presupuesto == null) {
            presupuesto = new Presupuesto();
            presupuesto.setCategoria(categoria);
            presupuesto.setUsuario(usuario);
        }
        presupuesto.setMontoLimite(limite);
        presupuestoRepository.save(presupuesto);   // INSERT si es nuevo, UPDATE si ya existía
        return null;
    }

    public String eliminar(Usuario usuario, Long id) {
        Presupuesto presupuesto = id == null ? null : presupuestoRepository.findById(id).orElse(null);
        if (presupuesto == null || presupuesto.getUsuario() == null
                || !presupuesto.getUsuario().getId().equals(usuario.getId())) {
            return "El presupuesto no existe.";
        }
        presupuestoRepository.delete(presupuesto);
        return null;
    }

    // Revisa cuánto llevamos gastado y si ya pasamos del 80 % o del 100 %
    // mete un aviso a la cola de alertas del TAD (si no había ya uno igual).
    // Regresa true si se generó una alerta nueva.
    public boolean revisar(GestorFinanzas gestor, Presupuesto presupuesto) {
        if (presupuesto.getMontoLimite() <= 0) {
            return false;   // evita dividir entre 0
        }
        double gastado = gestor.gastoDelMes(presupuesto.getCategoria().getId());
        // regla de tres: gastado es a límite como porcentaje es a 100
        int porcentaje = (int) Math.round(gastado * 100 / presupuesto.getMontoLimite());
        String categoria = presupuesto.getCategoria().getNombre();

        // primero preguntamos por el 100 %, si no, el de 80 % también se cumpliría
        if (porcentaje >= 100) {
            // el porcentaje se topa en 100; si se pasó, decimos por cuánto dinero
            String inicio = "Límite alcanzado en " + categoria + ":";
            String detalle = " ya usaste el 100 % de tu presupuesto mensual";
            double excedente = gastado - presupuesto.getMontoLimite();
            if (excedente > 0) {
                detalle = detalle + " y te pasaste por $" + String.format("%,.2f", excedente);
            }
            return gestor.agregarAlerta(inicio, inicio + detalle + ".");
        } else if (porcentaje >= 80) {
            String inicio = "Atención en " + categoria + ":";
            return gestor.agregarAlerta(inicio, inicio + " llevas " + porcentaje + " % de tu presupuesto mensual.");
        }
        return false;
    }

    // Se llama cada vez que registran un gasto: sólo revisa la categoría de ese gasto
    public boolean revisarCategoria(GestorFinanzas gestor, Usuario usuario, Categoria categoria) {
        if (categoria == null) {
            return false;
        }
        Presupuesto presupuesto = presupuestoRepository.findByUsuarioAndCategoria(usuario, categoria);
        if (presupuesto == null) {      // si no tiene presupuesto no hay nada que revisar
            return false;
        }
        return revisar(gestor, presupuesto);
    }

    // Se llama una vez al cargar los datos del usuario, para que salgan las alertas que ya había
    public void revisarTodos(GestorFinanzas gestor, Usuario usuario) {
        for (Presupuesto presupuesto : listar(usuario)) {
            revisar(gestor, presupuesto);
        }
    }
}
