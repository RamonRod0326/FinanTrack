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

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    // los boolean llevan "is" en vez de "get", así Thymeleaf lo lee como ${c.predefinida}
    public boolean isPredefinida() { return predefinida; }
    public void setPredefinida(boolean predefinida) { this.predefinida = predefinida; }
}
