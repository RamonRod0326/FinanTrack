package mx.edu.utez.finantrack.service;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.model.Presupuesto;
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

    public List<Presupuesto> listar() {
        return presupuestoRepository.findAll();
    }

    // Guarda el presupuesto de una categoría.
    // Si esa categoría ya tenía uno, no hacemos otro: sólo le cambiamos el límite.
    public String guardar(Categoria categoria, double limite) {
        if (categoria == null) {
            return "Selecciona una categoría.";
        }
        if (limite <= 0) {
            return "El límite debe ser mayor a 0.";
        }
        Presupuesto presupuesto = presupuestoRepository.findByCategoria(categoria);
        if (presupuesto == null) {
            presupuesto = new Presupuesto();
            presupuesto.setCategoria(categoria);
        }
        presupuesto.setMontoLimite(limite);
        presupuestoRepository.save(presupuesto);   // INSERT si es nuevo, UPDATE si ya existía
        return null;
    }

    // Revisa cuánto llevamos gastado y si ya pasamos del 80 % o del 100 %
    // mete un aviso a la cola de alertas del TAD.
    public void revisar(GestorFinanzas gestor, Presupuesto presupuesto) {
        double gastado = gestor.gastoDelMes(presupuesto.getCategoria().getId());
        // regla de tres: gastado es a límite como porcentaje es a 100
        int porcentaje = (int) Math.round(gastado * 100 / presupuesto.getMontoLimite());
        String categoria = presupuesto.getCategoria().getNombre();

        // primero preguntamos por el 100 %, si no, el de 80 % también se cumpliría
        if (porcentaje >= 100) {
            gestor.agregarAlerta("Límite alcanzado en " + categoria + ": llevas " + porcentaje + " % del presupuesto.");
        } else if (porcentaje >= 80) {
            gestor.agregarAlerta("Atención en " + categoria + ": llevas " + porcentaje + " % del presupuesto.");
        }
    }

    // Se llama cada vez que registran un gasto: sólo revisa la categoría de ese gasto
    public void revisarCategoria(GestorFinanzas gestor, Categoria categoria) {
        Presupuesto presupuesto = presupuestoRepository.findByCategoria(categoria);
        if (presupuesto != null) {      // si no tiene presupuesto no hay nada que revisar
            revisar(gestor, presupuesto);
        }
    }

    // Se llama una vez al cargar los datos, para que salgan las alertas que ya había
    public void revisarTodos(GestorFinanzas gestor) {
        for (Presupuesto presupuesto : listar()) {
            revisar(gestor, presupuesto);
        }
    }
}
