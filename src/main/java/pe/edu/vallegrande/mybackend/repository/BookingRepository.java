package pe.edu.vallegrande.mybackend.repository;

import pe.edu.vallegrande.mybackend.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    
}