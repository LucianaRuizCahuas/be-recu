package pe.edu.vallegrande.mybackend.service;

import pe.edu.vallegrande.mybackend.model.Booking;
import pe.edu.vallegrande.mybackend.model.BookingDetail;
import pe.edu.vallegrande.mybackend.repository.BookingRepository;
import pe.edu.vallegrande.mybackend.repository.BookingDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {
    
    private final BookingRepository bookingRepository;
    private final BookingDetailRepository bookingDetailRepository;

    @Autowired
    public BookingService(BookingRepository bookingRepository, BookingDetailRepository bookingDetailRepository) {
        this.bookingRepository = bookingRepository;
        this.bookingDetailRepository = bookingDetailRepository;
    }

    // --- 1. CREATE: Método Transaccional (ya existente y correcto) ---
    /**
     * Guarda la cabecera (Booking) y todos sus detalles (BookingDetail) en una única transacción.
     * Si una operación falla, todas se revierten.
     */
    @Transactional
    public Booking saveBookingTransaction(Booking booking) {
        
        // El CascadeType.ALL en la entidad Booking.java manejaría automáticamente 
        // el guardado de los detalles, pero esta implementación explícita es más segura 
        // y clara para demostrar el concepto transaccional.
        
        // 1. Guardar la CABECERA
        Booking savedBooking = bookingRepository.save(booking);
        
        // 2. Procesar y guardar los DETALLES
        if (booking.getDetails() != null) {
            for (BookingDetail detail : booking.getDetails()) {
                
                // 3. Asignar la referencia de la cabecera (Foreign Key) a cada detalle.
                detail.setBooking(savedBooking); 
                
                // 4. Guardar el detalle.
                bookingDetailRepository.save(detail);
            }
        }
        
        return savedBooking;
    }

    // --- 2. READ: Listar y Buscar (AGREGADOS) ---
    
    // ✅ AGREGADO: Listar todos
    public List<Booking> findAll() {
        return bookingRepository.findAll();
    }

    // ✅ AGREGADO: Buscar por ID
    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }
    
    // --- 3. UPDATE: Actualizar Cabecera (AGREGADO) ---
    
    // ✅ AGREGADO: Actualizar la cabecera
    @Transactional
    public Booking update(Booking booking) {
        // La actualización aquí se centra en los campos de la cabecera.
        return bookingRepository.findById(booking.getId())
                .map(existingBooking -> {
                    // Actualiza solo los campos que pueden cambiar
                    existingBooking.setCustomerId(booking.getCustomerId());
                    existingBooking.setTourPackageId(booking.getTourPackageId());
                    existingBooking.setTotalAmount(booking.getTotalAmount());
                    existingBooking.setStatus(booking.getStatus());
                    existingBooking.setIsPaid(booking.getIsPaid());
                    
                    // Si se necesita actualizar los detalles, se requeriría lógica adicional (eliminar/reinsertar detalles antiguos)
                    
                    return bookingRepository.save(existingBooking);
                })
                .orElseThrow(() -> new RuntimeException("Booking no encontrada para actualizar."));
    }
    
    // --- 4. DELETE: Eliminación Física (AGREGADO) ---
    
    // ✅ AGREGADO: Eliminar Físico (elimina la cabecera y los detalles por CASCADE)
    @Transactional // Usamos transaccionalidad para asegurar que si la eliminación falla, se revierta
    public void deletePermanently(Long id) {
        bookingRepository.deleteById(id);
        // Gracias a orphanRemoval=true y CascadeType.ALL en la entidad Booking, 
        // los detalles se eliminan automáticamente (si no, habría que usar bookingDetailRepository)
    }
}