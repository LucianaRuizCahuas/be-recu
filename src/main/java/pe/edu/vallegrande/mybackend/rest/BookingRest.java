package pe.edu.vallegrande.mybackend.rest;

import pe.edu.vallegrande.mybackend.model.Booking;
import pe.edu.vallegrande.mybackend.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List; // Necesario para Listar
import java.util.Optional; // Necesario para Buscar por ID

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/v1/api/booking") 
@Tag(name = "Booking API", description = "API para transacciones y gestión de reservas")
public class BookingRest {
    
    private final BookingService bookingService;

    @Autowired
    public BookingRest(BookingService bookingService) {
        this.bookingService = bookingService;
    }
    
    // --- 1. CREATE: REGISTRO TRANSACCIONAL (Ya existente) ---

    @PostMapping("/transaction")
    @Operation(summary = "CREATE | REGISTRO TRANSACCIONAL", description = "Guarda una reserva (cabecera) junto con sus detalles.")
    public ResponseEntity<Booking> saveBookingTransaction(@RequestBody Booking booking) {
        try {
            // Llama al servicio transaccional
            Booking newBooking = bookingService.saveBookingTransaction(booking);
            return new ResponseEntity<>(newBooking, HttpStatus.CREATED);
        } catch (Exception e) {
            System.err.println("Error al procesar la transacción: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    // --- 2. READ: LISTAR Y BUSCAR (AGREGADOS) ---
    
    // ✅ AGREGADO: LISTAR TODOS
    @GetMapping
    @Operation(summary = "READ | LISTAR TODOS", description = "Obtiene todas las reservas.")
    public List<Booking> findAll() {
        return bookingService.findAll();
    }
    
    // ✅ AGREGADO: BUSCAR POR ID
    @GetMapping("/{id}")
    @Operation(summary = "READ | BUSCAR POR ID", description = "Obtiene una reserva específica por su ID.")
    public ResponseEntity<Booking> findById(@PathVariable Long id) {
        Optional<Booking> booking = bookingService.findById(id);
        
        // Retorna 200 OK con el cuerpo o 404 NOT FOUND
        return booking.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                      .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    // --- 3. UPDATE: ACTUALIZAR CABECERA (AGREGADO) ---
    
    // ✅ AGREGADO: ACTUALIZAR
    @PutMapping("/{id}")
    @Operation(summary = "UPDATE | ACTUALIZAR RESERVA", description = "Actualiza los datos de la cabecera de una reserva existente.")
    public ResponseEntity<Booking> update(@PathVariable Long id, @RequestBody Booking booking) {
        booking.setId(id);
        try {
            Booking updatedBooking = bookingService.update(booking);
            return new ResponseEntity<>(updatedBooking, HttpStatus.OK);
        } catch (RuntimeException e) {
            // Se asume que el servicio lanza una RuntimeException si no encuentra el ID
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
    
    // --- 4. DELETE: ELIMINACIÓN FÍSICA (AGREGADO) ---
    
    // ✅ AGREGADO: ELIMINAR FÍSICO
    @DeleteMapping("/{id}")
    @Operation(summary = "DELETE | ELIMINACIÓN FÍSICA", description = "Elimina permanentemente una reserva por ID.")
    public ResponseEntity<Void> deletePermanently(@PathVariable Long id) {
        try {
            bookingService.deletePermanently(id);
            // Retorna 204 No Content, estándar para eliminación exitosa
            return ResponseEntity.noContent().build(); 
        } catch (RuntimeException e) {
            // Maneja el caso de que el ID no exista
            return new ResponseEntity<>(HttpStatus.NOT_FOUND); 
        }
    }
}