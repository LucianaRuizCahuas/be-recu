package pe.edu.vallegrande.mybackend.model;

import lombok.Data;
import jakarta.persistence.*;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonIgnore; 
// Asegúrate de que todas las importaciones necesarias estén al inicio, incluyendo lombok.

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

    // ✅ AGREGADO: Campo subTotal para mapear la columna que creaste en SQL Server
    @Column(name = "sub_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal subTotal; 

    @Column(name = "service_extra", columnDefinition = "TEXT")
    private String serviceExtra;
    
    // ✅ CLAVE: Relación a la cabecera (ignorada para evitar recursión JSON)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    @JsonIgnore 
    private Booking booking;
}