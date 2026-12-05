package mx.edu.utez.finantrack.service;

import mx.edu.utez.finantrack.model.MetaAhorro;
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

    public List<MetaAhorro> listar() {
        return metaRepository.findAll();
    }

    // Crea una meta que empieza en $0 ahorrados
    public String crear(String nombre, double objetivo, LocalDate fechaLimite) {
        if (nombre.isBlank()) {
            return "Escribe el nombre de la meta.";
        }
        if (objetivo <= 0) {
            return "El monto objetivo debe ser mayor a 0.";
        }
        MetaAhorro meta = new MetaAhorro();
        meta.setNombre(nombre);
        meta.setMontoObjetivo(objetivo);
        meta.setMontoAcumulado(0);
        meta.setFechaLimite(fechaLimite);   // puede venir null, no es obligatoria
        metaRepository.save(meta);
        return null;
    }

    // Le suma dinero a una meta (lo que pongan en el campo "Abonar")
    public String abonar(Long idMeta, double monto) {
        MetaAhorro meta = metaRepository.findById(idMeta).orElse(null);
        if (meta == null) {
            return "La meta no existe.";
        }
        if (monto <= 0) {
            return "El abono debe ser mayor a 0.";
        }
        meta.setMontoAcumulado(meta.getMontoAcumulado() + monto);
        metaRepository.save(meta);   // como ya tiene id, esto hace UPDATE
        return null;
    }
}
