package mx.edu.utez.finantrack.model;

import jakarta.persistence.*;
import java.time.LocalDate;

// Una meta para juntar dinero, ej. "Fondo de emergencia: $10,000"
@Entity
@Table(name = "metas_ahorro")
public class MetaAhorro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "monto_objetivo", nullable = false)
    private double montoObjetivo;      // cuánto queremos juntar

    @Column(name = "monto_acumulado", nullable = false)
    private double montoAcumulado;     // cuánto llevamos (sube con cada abono)

    @Column(name = "fecha_limite")
    private LocalDate fechaLimite;     // es opcional, puede ir vacía

    // Qué porcentaje llevamos. Lo topamos en 100 para que la barra no se salga
    // si alguien abona de más.
    public int porcentaje() {
        int avance = (int) (montoAcumulado * 100 / montoObjetivo);
        return Math.min(avance, 100);
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public double getMontoObjetivo() { return montoObjetivo; }
    public void setMontoObjetivo(double montoObjetivo) { this.montoObjetivo = montoObjetivo; }
    public double getMontoAcumulado() { return montoAcumulado; }
    public void setMontoAcumulado(double montoAcumulado) { this.montoAcumulado = montoAcumulado; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(LocalDate fechaLimite) { this.fechaLimite = fechaLimite; }
}
