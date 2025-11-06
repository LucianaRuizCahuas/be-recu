package pe.edu.vallegrande.mybackend.model;
import lombok.Data;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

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

    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate = LocalDate.now();

   @Column(name = "booking_type", nullable = false, length = 1, columnDefinition = "char(1)")
private String bookingType; // P=Presencial, V=Virtual

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "status", nullable = false, length = 1, columnDefinition = "char(1)")
private String status; // P=Pendiente, C=Confirmada, R=Rechazada

    @Column(name = "is_paid", nullable = false)
    private Boolean isPaid = false;

    // ✅ CLAVE TRANSACCIONAL: Relación a los detalles
    // CascadeType.ALL asegura que si guardamos o borramos la reserva, los detalles también se manejen.
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookingDetail> details;
}