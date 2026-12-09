package mx.edu.utez.finantrack.model;

import jakarta.persistence.*;

// Lo máximo que queremos gastar al mes en una categoría.
// Ej. Alimentación: $1,500. Cuando se pasa del 80 % o del 100 % sale una alerta.
@Entity
@Table(name = "presupuestos")
public class Presupuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // cada presupuesto es de una categoría
    @ManyToOne
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    @Column(name = "monto_limite", nullable = false)
    private double montoLimite;

    // Dueño del registro: cada usuario sólo ve lo suyo.
    // Se deja nullable en la tabla para que "update" pueda agregar la columna
    // a una base que ya tenía datos; DatosIniciales le asigna dueño a esos registros.
    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    public Long getId() { return id; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public double getMontoLimite() { return montoLimite; }
    public void setMontoLimite(double montoLimite) { this.montoLimite = montoLimite; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}
