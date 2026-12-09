package mx.edu.utez.finantrack.service;

import mx.edu.utez.finantrack.model.MetaAhorro;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.repository.MetaAhorroRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

// Metas de ahorro: crearlas y irles abonando dinero
@Service
public class MetaAhorroService {

    private final MetaAhorroRepository metaRepository;

    public MetaAhorroService(MetaAhorroRepository metaRepository) {
        this.metaRepository = metaRepository;
    }

    public List<MetaAhorro> listar(Usuario usuario) {
        return metaRepository.findByUsuarioOrderByNombre(usuario);
    }

    // La meta con ese id, sólo si es del usuario (null si no)
    public MetaAhorro buscar(Long id, Usuario usuario) {
        if (id == null) {
            return null;
        }
        MetaAhorro meta = metaRepository.findById(id).orElse(null);
        if (meta == null || meta.getUsuario() == null || !meta.getUsuario().getId().equals(usuario.getId())) {
            return null;
        }
        return meta;
    }

    // Crea una meta que empieza en $0 ahorrados
    public String crear(Usuario usuario, String nombre, Double objetivo, LocalDate fechaLimite) {
        String error = Validaciones.texto(nombre, "el nombre de la meta", Validaciones.MAX_NOMBRE_META);
        if (error == null) {
            error = Validaciones.monto(objetivo, "el monto objetivo", usuario.getMonedaPreferida());
        }
        if (error != null) {
            return error;
        }
        // la fecha es opcional, pero si la ponen tiene que ser en el futuro
        if (fechaLimite != null) {
            if (!fechaLimite.isAfter(LocalDate.now())) {
                return "La fecha límite debe ser posterior a hoy.";
            }
            if (fechaLimite.isAfter(LocalDate.now().plusYears(30))) {
                return "La fecha límite no puede ser de más de 30 años.";
            }
        }
        for (MetaAhorro m : listar(usuario)) {
            if (m.getNombre().equalsIgnoreCase(nombre.trim())) {
                return "Ya tienes una meta con ese nombre.";
            }
        }
        MetaAhorro meta = new MetaAhorro();
        meta.setNombre(nombre.trim());
        meta.setMontoObjetivo(objetivo);
        meta.setMontoAcumulado(0);
        meta.setFechaLimite(fechaLimite);
        meta.setUsuario(usuario);
        metaRepository.save(meta);
        return null;
    }

    // Le suma dinero a una meta (lo que pongan en el campo "Abonar")
    public String abonar(Usuario usuario, Long idMeta, Double monto) {
        MetaAhorro meta = buscar(idMeta, usuario);
        if (meta == null) {
            return "La meta no existe.";
        }
        if (meta.completada()) {
            return "La meta \"" + meta.getNombre() + "\" ya está completada.";
        }
        String error = Validaciones.monto(monto, "el abono", usuario.getMonedaPreferida());
        if (error != null) {
            return error;
        }
        // no dejamos que se pase del objetivo
        if (monto > meta.restante() + 0.001) {
            return "Sólo faltan $" + String.format("%,.2f", meta.restante()) + " para completar la meta.";
        }
        meta.setMontoAcumulado(meta.getMontoAcumulado() + monto);
        metaRepository.save(meta);   // como ya tiene id, esto hace UPDATE
        return null;
    }
}
