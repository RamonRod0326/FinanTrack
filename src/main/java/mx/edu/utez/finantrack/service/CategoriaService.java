package mx.edu.utez.finantrack.service;

import mx.edu.utez.finantrack.model.Categoria;
import mx.edu.utez.finantrack.repository.CategoriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Lógica de las categorías: listar, buscar y agregar nuevas
@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<Categoria> listar() {
        return categoriaRepository.findAllByOrderByNombre();
    }

    // Igual que en cuentas: null si no viene id o si no existe
    public Categoria buscar(Long id) {
        if (id == null) {
            return null;
        }
        return categoriaRepository.findById(id).orElse(null);
    }

    // Agrega una categoría personalizada. Regresa null o el mensaje de error.
    public String crear(String nombre) {
        if (nombre.isBlank()) {
            return "Escribe el nombre de la categoría.";
        }
        // que no se repita (Mascotas y mascotas cuentan como la misma)
        for (Categoria c : listar()) {
            if (c.getNombre().equalsIgnoreCase(nombre.trim())) {
                return "Esa categoría ya existe.";
            }
        }
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre.trim());
        categoria.setPredefinida(false);   // la hizo el usuario
        categoriaRepository.save(categoria);
        return null;
    }
}
