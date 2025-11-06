package pe.edu.vallegrande.mybackend.model;

import lombok.Data;
import jakarta.persistence.*;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonIgnore; // Importación necesaria

@Entity
@Data
@Table(name = "booking_detail")
public class BookingDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "service_extra", columnDefinition = "TEXT")
    private String serviceExtra;
    
    // ✅ CORRECCIÓN CLAVE: Ignorar la referencia de vuelta a la cabecera (Booking)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    @JsonIgnore 
    private Booking booking;
}