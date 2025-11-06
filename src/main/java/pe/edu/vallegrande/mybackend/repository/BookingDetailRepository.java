package pe.edu.vallegrande.mybackend.repository;

import pe.edu.vallegrande.mybackend.model.BookingDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingDetailRepository extends JpaRepository<BookingDetail, Long> {
    
}