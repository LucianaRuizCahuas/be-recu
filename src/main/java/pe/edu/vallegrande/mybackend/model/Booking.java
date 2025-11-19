package pe.edu.vallegrande.mybackend.model;

import lombok.Data;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat; // <-- NECESARIO PARA EL FORMATO DE FECHA

@Entity
@Data
@Table(name = "booking")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId; 

    @Column(name = "tour_package_id", nullable = false)
    private Long tourPackageId;

    // ✅ CORRECCIÓN CLAVE: Asegura que Jackson (el serializador de JSON) maneje el formato DATE
    @Column(name = "booking_date", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate bookingDate = LocalDate.now();

    @Column(name = "booking_type", nullable = false, length = 1, columnDefinition = "char(1)")
    private String bookingType; // P=Presencial, V=Virtual

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "status", nullable = false, length = 1, columnDefinition = "char(1)")
    private String status; // P=Pendiente, C=Confirmada, R=Rechazada

    @Column(name = "is_paid", nullable = false)
    private Boolean isPaid = false;

    // ✅ Relación a los detalles
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookingDetail> details;
}