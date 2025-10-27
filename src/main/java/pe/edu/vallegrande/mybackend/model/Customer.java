package pe.edu.vallegrande.mybackend.model;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Data
@Table(name = "customer") // nombre exacto de la tabla en SQL Server
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "document_type", nullable = false, length = 3)
    private String documentType; // (DNI, PAS, CE)

    @Column(name = "document_number", nullable = false, unique = true, length = 20)
    private String documentNumber;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "email", unique = true, length = 100)
    private String email;

    @CreationTimestamp
    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "birth_date")
    private java.time.LocalDate birthDate;

    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified = false;

    @Column(name = "state", nullable = false, length = 1)
    private String state = "A"; // A = Activo, I = Inactivo
}
