package pe.edu.vallegrande.mybackend.rest;

import pe.edu.vallegrande.mybackend.model.Customer;
import pe.edu.vallegrande.mybackend.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/v1/api/customer")    // http://localhost:8086/v1/api/customer 
@Tag(name = "Customer API", description = "API for Customer management")
public class CustomerRest {

    private final CustomerService customerService;

    @Autowired
    public CustomerRest(CustomerService customerService) {
        this.customerService = customerService;
    }

    
    // 🔍 READ - Listar Todos - tipo GET
    @GetMapping
    @Operation(summary = "READ | LISTAR TODOS", description = "Obtiene la lista completa de clientes.")
    public List<Customer> findAll() {
        return customerService.findAll();
    }

   

    // 🔍 READ - Listar por Estado - tipo GET
    @GetMapping("/{id}")
    @Operation(summary = "READ | BUSCAR POR ID", description = "Obtiene un cliente según su ID.")
    public Optional<Customer> findById(@PathVariable Integer id) {
        return customerService.findById(id);
    }

    
    // 🔍 READ - Listar por ID - tipo GET
    @GetMapping("/state/{state}")
    @Operation(summary = "READ | BUSCAR POR ESTADO", description = "Obtiene clientes según su estado (A/I).")
    public List<Customer> findByState(@PathVariable String state) {
        return customerService.findByState(state);
    }

    
    // ✅ CREATE - Registrar nuevo - tipo POST 
    @PostMapping("/save")
    @Operation(summary = "CREATE | CREAR CLIENTE", description = "Crea un nuevo cliente con estado activo por defecto.")
    public Customer save(@RequestBody Customer customer) {
        return customerService.save(customer);
    }

    
    // ✏️ UPDATE - Actualizar (Editar) - tipo PUT  
    @PutMapping("/update/{id}")
    @Operation(summary = "UPDATE | EDITAR CLIENTE", description = "Actualiza los datos de un cliente existente.")
    public Customer update(@RequestBody Customer customer, @PathVariable Integer id) {
        customer.setId(id);
        return customerService.update(customer);
    }

    
    // ❌ DELETE - Eliminado lógico (Cambio de Estado) por ID - tipo PATCH  
    @PatchMapping("/delete/{id}")
    @Operation(summary = "DELETE | DESACTIVAR CLIENTE", description = "Desactiva un cliente (estado = I).")
    public ResponseEntity<Customer> delete(@PathVariable Integer id) {
        Customer deletedCustomer = customerService.delete(id);
        return ResponseEntity.ok(deletedCustomer);
    }

    
    // ♻️ RESTORE - Restauración lógica (Cambio de Estado) por ID - tipo PATCH 
    @PatchMapping("/restore/{id}")
    @Operation(summary = "RESTORE | REACTIVAR CLIENTE", description = "Restaura un cliente (estado = A).")
    public ResponseEntity<Customer> restore(@PathVariable Integer id) {
        Customer restoredCustomer = customerService.restore(id);
        return ResponseEntity.ok(restoredCustomer);
    }

    // 🗑️ ELIMINACIÓN FÍSICA (Hard Delete) - AGREGADO
    @DeleteMapping("/{id}")
    @Operation(summary = "DELETE | ELIMINACIÓN FÍSICA", description = "Elimina permanentemente un cliente por ID.")
    public ResponseEntity<Void> deletePermanently(@PathVariable Integer id) {
        customerService.deletePermanently(id);
        // Retorna 204 No Content, que indica éxito sin cuerpo de respuesta
        return ResponseEntity.noContent().build(); 
    }
}
