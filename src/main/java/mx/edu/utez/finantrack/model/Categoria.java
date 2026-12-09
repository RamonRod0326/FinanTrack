package mx.edu.utez.finantrack.model;

import jakarta.persistence.*;

// Categorías para clasificar ingresos y gastos (Alimentación, Vivienda, Transporte...)
@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    // true = ya venía con el sistema, false = la agregó el usuario en la página de Categorías
    @Column(nullable = false)
    private boolean predefinida;

    // "gasto" o "ingreso": así los presupuestos sólo muestran categorías de gasto
    // y no se puede registrar un gasto con la categoría "Salario"
    @Column(length = 10)
    private String tipo;

    // null = categoría base (la administra el ADMIN y la ven todos)
    // con usuario = categoría personalizada que sólo ve ese usuario
    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    // los boolean llevan "is" en vez de "get", así Thymeleaf lo lee como ${c.predefinida}
    public boolean isPredefinida() { return predefinida; }
    public void setPredefinida(boolean predefinida) { this.predefinida = predefinida; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}
