package mx.edu.utez.finantrack.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Persona que usa el sistema. Tiene los datos que pide el documento del proyecto:
// id (UUID), nombre completo, correo, contraseña encriptada, fecha de registro y moneda.
// El rol dice qué puede hacer:
//   USUARIO -> maneja sus propias cuentas, movimientos, presupuestos y metas
//   ADMIN   -> administra usuarios, roles y el catálogo de categorías base
@Entity
@Table(name = "usuarios")
public class Usuario {

    public static final String ROL_ADMIN = "ADMIN";
    public static final String ROL_USUARIO = "USUARIO";

    // UUID = identificador alfanumérico que genera Hibernate (ej. 3f2a9c1e-...)
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_usuario")
    private String id;

    @Column(name = "nombre_completo", nullable = false, length = 60)
    private String nombreCompleto;

    // unique = no puede haber dos usuarios con el mismo correo
    @Column(name = "correo_electronico", nullable = false, unique = true, length = 80)
    private String correo;

    // Nunca guardamos la contraseña tal cual, sólo su versión encriptada
    @Column(name = "contrasena_hash", nullable = false)
    private String contrasenaHash;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "moneda_preferida", nullable = false, length = 3)
    private String monedaPreferida;   // MXN, USD o EUR

    @Column(nullable = false, length = 10)
    private String rol;

    // Si el admin lo desactiva ya no puede entrar
    @Column(nullable = false)
    private boolean activo = true;

    public boolean esAdmin() {
        return ROL_ADMIN.equals(rol);
    }

    public String getId() { return id; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getContrasenaHash() { return contrasenaHash; }
    public void setContrasenaHash(String contrasenaHash) { this.contrasenaHash = contrasenaHash; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public String getMonedaPreferida() { return monedaPreferida; }
    public void setMonedaPreferida(String monedaPreferida) { this.monedaPreferida = monedaPreferida; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
