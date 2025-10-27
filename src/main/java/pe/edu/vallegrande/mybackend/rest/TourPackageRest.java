package pe.edu.vallegrande.mybackend.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import pe.edu.vallegrande.mybackend.model.TourPackage;
import pe.edu.vallegrande.mybackend.service.TourPackageService;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*")        // ✅ Permitir conexión con Angular 
@RestController
@RequestMapping("/v1/api/tour-packages")        // ✅ http://localhost:8086/v1/api/tour-packages 
@Tag(name = "Tour Packages API", description = "API for managing tour packages")
public class TourPackageRest {

    // ✅ Inyección del service 

    private final TourPackageService service;

    @Autowired
    public TourPackageRest(TourPackageService service) {
        this.service = service;
    }

    // 🔍 READ - Listar Todos - tipo GET
    @GetMapping
    @Operation(summary = "READ | LISTAR TODOS", description = "Obtiene la lista completa de clientes.")
    public List<TourPackage> findAll() {
        return service.findAll();
    }

    // 🔍 READ - Listar por Estado - tipo GET
    @GetMapping("/state/{state}")
    @Operation(summary = "READ | BUSCAR POR ESTADO", description = "Obtiene clientes según su estado (A/I).")
    public List<TourPackage> findByState(@PathVariable String state) {
        return service.findByState(state);
    }

    // 🔍 READ - Listar por ID - tipo GET
    @GetMapping("/{id}")
    @Operation(summary = "READ | BUSCAR POR ID", description = "Obtiene un cliente según su ID.")
    public Optional<TourPackage> findById(@PathVariable Long id) {
        return service.findById(id);
    }

    // ✅ CREATE - Registrar nuevo - tipo POST 
    @PostMapping("/save")
    @Operation(summary = "CREATE | CREAR CLIENTE", description = "Crea un nuevo cliente con estado activo por defecto.")
    public TourPackage save(@RequestBody TourPackage tourPackage) {
        return service.save(tourPackage);
    }

    // ✏️ UPDATE - Actualizar (Editar) - tipo PUT 
    @PutMapping("/update/{id}")
    @Operation(summary = "UPDATE | EDITAR CLIENTE", description = "Actualiza los datos de un cliente existente.")
    public TourPackage update(@PathVariable Long id, @RequestBody TourPackage tourPackage) {
        tourPackage.setId(id);
        return service.update(tourPackage);
    }

    // ❌ DELETE - Eliminado lógico (Cambio de Estado) por ID - tipo PATCH 
    @PatchMapping("/delete/{id}")
    @Operation(summary = "DELETE | DESACTIVAR CLIENTE", description = "Desactiva un cliente (estado = I).")
    public TourPackage delete(@PathVariable Long id) {
        return service.delete(id);
    }

    // ♻️ RESTORE - Restauración lógica (Cambio de Estado) por ID - tipo PATCH 
    @PatchMapping("/restore/{id}")
    @Operation(summary = "RESTORE | REACTIVAR CLIENTE", description = "Restaura un cliente (estado = A).")
    public TourPackage restore(@PathVariable Long id) {
        return service.restore(id);
    }
}
