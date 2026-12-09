package mx.edu.utez.finantrack.service;

import jakarta.servlet.http.HttpSession;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.repository.UsuarioRepository;
import mx.edu.utez.finantrack.seguridad.Encriptador;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

// Registro, inicio de sesión, perfil y la administración de usuarios (sólo ADMIN).
@Service
public class UsuarioService {

    // Nombre con el que guardamos en la sesión el id del usuario que entró
    public static final String EN_SESION = "idUsuario";
    public static final String[] MONEDAS = {"MXN", "USD", "EUR"};

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // ---------------- Sesión ----------------

    // El usuario que tiene la sesión abierta (null si nadie ha entrado)
    public Usuario actual(HttpSession session) {
        Object id = session.getAttribute(EN_SESION);
        if (id == null) {
            return null;
        }
        return usuarioRepository.findById(id.toString()).orElse(null);
    }

    // Revisa correo y contraseña. Regresa el usuario si son correctos, o null.
    // El mensaje de error es el mismo para los dos casos para no dar pistas
    // de qué correos están registrados.
    public Usuario iniciarSesion(String correo, String contrasena) {
        if (correo == null || contrasena == null) {
            return null;
        }
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo.trim());
        if (usuario == null || !Encriptador.coincide(contrasena, usuario.getContrasenaHash())) {
            return null;
        }
        return usuario;
    }

    // ---------------- Registro y perfil ----------------

    // Crea una cuenta de usuario normal. Regresa null si se guardó o el error.
    public String registrar(String nombre, String correo, String contrasena, String confirmacion, String moneda) {
        String error = Validaciones.nombrePersona(nombre);
        if (error == null) {
            error = Validaciones.correo(correo);
        }
        if (error == null) {
            error = Validaciones.contrasena(contrasena);
        }
        if (error != null) {
            return error;
        }
        if (!contrasena.equals(confirmacion)) {
            return "Las contraseñas no coinciden.";
        }
        if (!monedaValida(moneda)) {
            return "Selecciona una moneda válida.";
        }
        if (usuarioRepository.findByCorreoIgnoreCase(correo.trim()) != null) {
            return "Ya existe una cuenta con ese correo.";
        }
        crear(nombre, correo, contrasena, moneda, Usuario.ROL_USUARIO);
        return null;
    }

    // Lo usan el registro y DatosIniciales (para el admin y el usuario de prueba)
    public Usuario crear(String nombre, String correo, String contrasena, String moneda, String rol) {
        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(limpiarEspacios(nombre));
        usuario.setCorreo(correo.trim().toLowerCase());
        usuario.setContrasenaHash(Encriptador.encriptar(contrasena));
        usuario.setFechaRegistro(LocalDateTime.now());
        usuario.setMonedaPreferida(moneda);
        usuario.setRol(rol);
        usuario.setActivo(true);
        return usuarioRepository.save(usuario);
    }

    public String actualizarPerfil(Usuario usuario, String nombre, String moneda) {
        String error = Validaciones.nombrePersona(nombre);
        if (error != null) {
            return error;
        }
        if (!monedaValida(moneda)) {
            return "Selecciona una moneda válida.";
        }
        usuario.setNombreCompleto(limpiarEspacios(nombre));
        usuario.setMonedaPreferida(moneda);
        usuarioRepository.save(usuario);
        return null;
    }

    public String cambiarContrasena(Usuario usuario, String actual, String nueva, String confirmacion) {
        if (!Encriptador.coincide(actual, usuario.getContrasenaHash())) {
            return "La contraseña actual no es correcta.";
        }
        String error = Validaciones.contrasena(nueva);
        if (error != null) {
            return error;
        }
        if (!nueva.equals(confirmacion)) {
            return "Las contraseñas nuevas no coinciden.";
        }
        if (nueva.equals(actual)) {
            return "La contraseña nueva debe ser diferente a la actual.";
        }
        usuario.setContrasenaHash(Encriptador.encriptar(nueva));
        usuarioRepository.save(usuario);
        return null;
    }

    // ---------------- Administración (sólo ADMIN) ----------------

    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByFechaRegistroDesc();
    }

    public Usuario buscar(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return usuarioRepository.findById(id).orElse(null);
    }

    public long contarAdmins() {
        return usuarioRepository.countByRol(Usuario.ROL_ADMIN);
    }

    public long contarUsuarios() {
        return usuarioRepository.countByRol(Usuario.ROL_USUARIO);
    }

    // Cambia USUARIO <-> ADMIN. No puedes cambiarte a ti mismo
    // (así nunca se queda el sistema sin administrador por accidente).
    public String cambiarRol(Usuario admin, String idUsuario) {
        Usuario usuario = buscar(idUsuario);
        if (usuario == null) {
            return "El usuario no existe.";
        }
        if (usuario.getId().equals(admin.getId())) {
            return "No puedes cambiar tu propio rol.";
        }
        usuario.setRol(usuario.esAdmin() ? Usuario.ROL_USUARIO : Usuario.ROL_ADMIN);
        usuarioRepository.save(usuario);
        return null;
    }

    // Activa o desactiva (un usuario desactivado ya no puede entrar)
    public String cambiarActivo(Usuario admin, String idUsuario) {
        Usuario usuario = buscar(idUsuario);
        if (usuario == null) {
            return "El usuario no existe.";
        }
        if (usuario.getId().equals(admin.getId())) {
            return "No puedes desactivar tu propia cuenta.";
        }
        usuario.setActivo(!usuario.isActivo());
        usuarioRepository.save(usuario);
        return null;
    }

    // ---------------- Apoyo ----------------

    public static boolean monedaValida(String moneda) {
        for (String m : MONEDAS) {
            if (m.equals(moneda)) {
                return true;
            }
        }
        return false;
    }

    // "  Ana   López " -> "Ana López"
    private static String limpiarEspacios(String texto) {
        return texto.trim().replaceAll("\\s+", " ");
    }
}
