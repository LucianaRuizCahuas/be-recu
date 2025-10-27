package pe.edu.vallegrande.mybackend.service;

import pe.edu.vallegrande.mybackend.model.TourPackage;
import java.util.List;
import java.util.Optional;

public interface TourPackageService {

    // 🔍 Listar todos
    List<TourPackage> findAll();

    // 🔍 Listar por estado
    List<TourPackage> findByState(String state);

    // 🔍 Buscar por ID
    Optional<TourPackage> findById(Long id);

    // ✅ Crear
    TourPackage save(TourPackage tourPackage);

    // ✏️ Actualizar
    TourPackage update(TourPackage tourPackage);

    // ❌ Eliminar lógico
    TourPackage delete(Long id);

    // ♻️ Restaurar lógico
    TourPackage restore(Long id);
}
