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
import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class BookingService {
    
    private final BookingRepository bookingRepository;
    private final BookingDetailRepository bookingDetailRepository;

    @Autowired
    public BookingService(BookingRepository bookingRepository, BookingDetailRepository bookingDetailRepository) {
        this.bookingRepository = bookingRepository;
        this.bookingDetailRepository = bookingDetailRepository;
    }

    // --- 1. CREATE: Método Transaccional (PERSISTENCIA FINAL CORREGIDA) ---
    @Transactional
    public Booking saveBookingTransaction(Booking booking) {
        
        BigDecimal calculatedTotal = BigDecimal.ZERO;

        // 0. BLINDAJE DE CAMPOS NOT NULL (Mantenemos el blindaje de seguridad)
        if (booking.getStatus() == null) {
             booking.setStatus("P");
        }
        if (booking.getBookingDate() == null) {
            booking.setBookingDate(LocalDate.now());
        }
        if (booking.getIsPaid() == null) {
            booking.setIsPaid(false);
        }
        if (booking.getBookingType() == null) {
            booking.setBookingType("P");
        }
        
        // 1. Procesar, CALCULAR, ASIGNAR SUBTOTAL y ASIGNAR CABECERA
        if (booking.getDetails() != null) {
            for (BookingDetail detail : booking.getDetails()) {
                
                BigDecimal subTotal = detail.getUnitPrice().multiply(new BigDecimal(detail.getQuantity()));
                
                detail.setSubTotal(subTotal); 
                calculatedTotal = calculatedTotal.add(subTotal);
                
                // ✅ CORRECCIÓN CLAVE 1: Asignar la cabecera al detalle.
                detail.setBooking(booking); 
            }
        }
        
        // 2. Asignar el total calculado
        booking.setTotalAmount(calculatedTotal); 
        
        // 3. Guardar la CABECERA.
        // ESTA ES LA ÚNICA LLAMADA A SAVE REQUERIDA. CascadeType.ALL se encarga de los detalles.
        Booking savedBooking = bookingRepository.save(booking); 
        
        // 4. ELIMINAMOS EL GUARDADO EXPLÍCITO DE LOS DETALLES (COMO EN EL CÓDIGO FINAL DEBIDO AL ERROR JPA)
        /* El código anterior aquí era:
         if (booking.getDetails() != null) {
             for (BookingDetail detail : booking.getDetails()) {
                 detail.setBooking(savedBooking); 
                 bookingDetailRepository.save(detail); // ESTO CAUSABA EL ERROR DE JPA
             }
         }
        */
        
        return savedBooking;
    }

    // --- 2. READ: Listar y Buscar (Correcto) ---
    
    public List<Booking> findAll() {
        return bookingRepository.findAll();
    }

    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }
    
    // --- 3. UPDATE: Actualizar Cabecera (Correcto) ---
    
    @Transactional
    public Booking update(Booking booking) {
        return bookingRepository.findById(booking.getId())
                .map(existingBooking -> {
                    if (booking.getStatus() != null) { 
                        existingBooking.setStatus(booking.getStatus());
                    }
                    existingBooking.setCustomerId(booking.getCustomerId());
                    existingBooking.setTourPackageId(booking.getTourPackageId());
                    existingBooking.setTotalAmount(booking.getTotalAmount());
                    existingBooking.setIsPaid(booking.getIsPaid());
                    
                    return bookingRepository.save(existingBooking);
                })
                .orElseThrow(() -> new RuntimeException("Booking no encontrada para actualizar."));
    }
    
    // --- 4. DELETE: Eliminación Física (Correcto) ---
    
    @Transactional
    public void deletePermanently(Long id) {
        bookingRepository.deleteById(id);
    }
}