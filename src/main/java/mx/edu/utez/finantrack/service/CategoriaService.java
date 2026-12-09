package mx.edu.utez.finantrack.service;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.model.Usuario;
import mx.edu.utez.finantrack.repository.CategoriaRepository;
import mx.edu.utez.finantrack.repository.PresupuestoRepository;
import mx.edu.utez.finantrack.repository.TransaccionRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

// Lógica de las categorías.
//   - Las categorías BASE (sin dueño) las crea, cambia y borra el ADMIN; las ven todos.
//   - Cada USUARIO puede agregar las suyas (personalizadas), que sólo ve él.
@Service
public class CategoriaService {

    public static final String GASTO = "gasto";
    public static final String INGRESO = "ingreso";

    private final CategoriaRepository categoriaRepository;
    private final TransaccionRepository transaccionRepository;
    private final PresupuestoRepository presupuestoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, TransaccionRepository transaccionRepository,
                            PresupuestoRepository presupuestoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.transaccionRepository = transaccionRepository;
        this.presupuestoRepository = presupuestoRepository;
    }

    // Lo que ve cada quien: el admin sólo las base, el usuario las base + las suyas
    public List<Categoria> listar(Usuario usuario) {
        if (usuario.esAdmin()) {
            return categoriaRepository.findByUsuarioIsNullOrderByNombre();
        }
        return categoriaRepository.findByUsuarioIsNullOrUsuarioOrderByNombre(usuario);
    }

    // Sólo las de un tipo ("gasto" o "ingreso"), para llenar los <select>
    public List<Categoria> listar(Usuario usuario, String tipo) {
        List<Categoria> resultado = new ArrayList<>();
        for (Categoria c : listar(usuario)) {
            if (tipo.equals(c.getTipo())) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    // Busca una categoría que el usuario pueda usar (base o suya). null si no.
    public Categoria buscar(Long id, Usuario usuario) {
        if (id == null) {
            return null;
        }
        Categoria categoria = categoriaRepository.findById(id).orElse(null);
        if (categoria == null || !puedeVer(categoria, usuario)) {
            return null;
        }
        return categoria;
    }

    // Agrega una categoría. Si la crea el admin es BASE, si no es personalizada.
    // Regresa null o el mensaje de error.
    public String crear(Usuario usuario, String nombre, String tipo) {
        String error = validar(nombre, tipo);
        if (error != null) {
            return error;
        }
        if (existeNombre(usuario, nombre, null)) {
            return "Esa categoría ya existe.";
        }
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre.trim());
        categoria.setTipo(tipo);
        if (usuario.esAdmin()) {
            categoria.setPredefinida(true);    // base: la ven todos
            categoria.setUsuario(null);
        } else {
            categoria.setPredefinida(false);   // personalizada
            categoria.setUsuario(usuario);
        }
        categoriaRepository.save(categoria);
        return null;
    }

    // Cambia el nombre. El admin edita las base; el usuario sólo las suyas.
    public String editar(Usuario usuario, Long id, String nombre) {
        Categoria categoria = buscar(id, usuario);
        if (categoria == null || !puedeModificar(categoria, usuario)) {
            return "No puedes modificar esa categoría.";
        }
        String error = Validaciones.texto(nombre, "el nombre de la categoría", Validaciones.MAX_NOMBRE_CATEGORIA);
        if (error != null) {
            return error;
        }
        if (existeNombre(usuario, nombre, id)) {
            return "Ya existe otra categoría con ese nombre.";
        }
        categoria.setNombre(nombre.trim());
        categoriaRepository.save(categoria);
        return null;
    }

    // Borra una categoría si nadie la está usando
    public String eliminar(Usuario usuario, Long id) {
        Categoria categoria = buscar(id, usuario);
        if (categoria == null || !puedeModificar(categoria, usuario)) {
            return "No puedes eliminar esa categoría.";
        }
        if (transaccionRepository.existsByCategoria(categoria)) {
            return "No se puede eliminar \"" + categoria.getNombre() + "\" porque tiene movimientos registrados.";
        }
        if (presupuestoRepository.existsByCategoria(categoria)) {
            return "No se puede eliminar \"" + categoria.getNombre() + "\" porque tiene un presupuesto.";
        }
        categoriaRepository.delete(categoria);
        return null;
    }

    // El admin modifica las base; el usuario sólo las que él creó
    public boolean puedeModificar(Categoria categoria, Usuario usuario) {
        if (usuario.esAdmin()) {
            return categoria.getUsuario() == null;
        }
        return categoria.getUsuario() != null && categoria.getUsuario().getId().equals(usuario.getId());
    }

    // ---------- apoyo ----------

    private String validar(String nombre, String tipo) {
        String error = Validaciones.texto(nombre, "el nombre de la categoría", Validaciones.MAX_NOMBRE_CATEGORIA);
        if (error != null) {
            return error;
        }
        if (!GASTO.equals(tipo) && !INGRESO.equals(tipo)) {
            return "Selecciona si la categoría es de gasto o de ingreso.";
        }
        return null;
    }

    private boolean puedeVer(Categoria categoria, Usuario usuario) {
        if (categoria.getUsuario() == null) {
            return true;   // las base las ve todo mundo
        }
        return usuario != null && categoria.getUsuario().getId().equals(usuario.getId());
    }

    // ¿Ya hay una con ese nombre entre las que ve el usuario? (Mascotas = mascotas)
    // idIgnorar es para que al editar no choque consigo misma.
    private boolean existeNombre(Usuario usuario, String nombre, Long idIgnorar) {
        for (Categoria c : listar(usuario)) {
            if (c.getNombre().equalsIgnoreCase(nombre.trim()) && !c.getId().equals(idIgnorar)) {
                return true;
            }
        }
        return false;
    }
}
