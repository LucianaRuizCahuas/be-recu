package pe.edu.vallegrande.mybackend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
@Table(name = "tour_package")  // 🗄️ Debe coincidir con el nombre de la tabla SQL
public class TourPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id") // ✅ Coincide con la BD
    private Long id;

    @Column(name = "package_name", nullable = false, length = 100)
    private String packageName;

    @Column(name = "descripcion") // ✅ Nombre exacto en la BD
    private String descripcion;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(columnDefinition = "CHAR(6)")
    private String ubigeoCode;  // 🔗 FK: Ubigeo(code)

    @Column(name = "driver_id")
    private Integer driverId;   // 🔗 FK: Driver(id)

    @Column(name = "state", length = 1, nullable = false)
    private String state;
}
