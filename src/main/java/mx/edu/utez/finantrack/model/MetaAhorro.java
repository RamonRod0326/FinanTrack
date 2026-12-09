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

    // Dueño del registro: cada usuario sólo ve lo suyo.
    // Se deja nullable en la tabla para que "update" pueda agregar la columna
    // a una base que ya tenía datos; DatosIniciales le asigna dueño a esos registros.
    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    // Qué porcentaje llevamos. Lo topamos en 100 para que la barra no se salga
    // si alguien abona de más.
    public int porcentaje() {
        if (montoObjetivo <= 0) {
            return 0;   // evita dividir entre 0
        }
        int avance = (int) (montoAcumulado * 100 / montoObjetivo);
        return Math.min(avance, 100);
    }

    // Ya se juntó todo el dinero
    public boolean completada() {
        return montoObjetivo > 0 && montoAcumulado >= montoObjetivo;
    }

    // Lo que falta para llegar al objetivo (nunca negativo)
    public double restante() {
        return Math.max(montoObjetivo - montoAcumulado, 0);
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
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}
