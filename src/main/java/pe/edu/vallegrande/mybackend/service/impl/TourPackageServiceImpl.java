package pe.edu.vallegrande.mybackend.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.vallegrande.mybackend.model.TourPackage;
import pe.edu.vallegrande.mybackend.repository.TourPackageRepository;
import pe.edu.vallegrande.mybackend.service.TourPackageService;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class TourPackageServiceImpl implements TourPackageService {

    private final TourPackageRepository repository;

    @Autowired
    public TourPackageServiceImpl(TourPackageRepository repository) {
        this.repository = repository;
    }

    // 🔍 Listar todos
    @Override
    public List<TourPackage> findAll() {
        log.info("Listando todos los paquetes turísticos");
        return repository.findAll();
    }

    // 🔍 Listar por estado
    @Override
    public List<TourPackage> findByState(String state) {
        log.info("Listando paquetes turísticos por estado: {}", state);
        return repository.findByState(state);
    }

    // 🔍 Buscar por ID
    @Override
    public Optional<TourPackage> findById(Long id) {
        log.info("Buscando paquete turístico por ID: {}", id);
        return repository.findById(id);
    }

    // ✅ Crear
    @Override
    public TourPackage save(TourPackage tourPackage) {
        log.info("Registrando paquete turístico: {}", tourPackage);
        tourPackage.setState("A");
        return repository.save(tourPackage);
    }

    // ✏️ Actualizar
    @Override
    public TourPackage update(TourPackage tourPackage) {
        log.info("Actualizando paquete turístico: {}", tourPackage);
        return repository.save(tourPackage);
    }

    // ❌ Eliminar lógico
    @Override
    public TourPackage delete(Long id) {
        log.info("Eliminando (lógicamente) paquete con ID: {}", id);
        TourPackage pkg = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("TourPackage not found"));
        pkg.setState("I");
        return repository.save(pkg);
    }

    // ♻️ Restaurar lógico
    @Override
    public TourPackage restore(Long id) {
        log.info("Restaurando paquete con ID: {}", id);
        TourPackage pkg = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("TourPackage not found"));
        pkg.setState("A");
        return repository.save(pkg);
    }
}
