package pe.edu.vallegrande.mybackend.service.impl;

import pe.edu.vallegrande.mybackend.model.Customer;
import pe.edu.vallegrande.mybackend.repository.CustomerRepository;
import pe.edu.vallegrande.mybackend.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Autowired
    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // --- Métodos de Lectura ---
    @Override
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Override
    public Optional<Customer> findById(Integer id) {
        return customerRepository.findById(id);
    }

    @Override
    public List<Customer> findByState(String state) {
        return customerRepository.findByState(state);
    }

    // --- CREATE (POST) ---
    @Override
    public Customer save(Customer customer) {
        customer.setState("A");
        customer.setIsVerified(false);
        // fechaRegistro se maneja con @CreationTimestamp
        return customerRepository.save(customer);
    }

    // --- UPDATE (PUT) con Auditoría de Fecha ---
    @Override
    public Customer update(Customer customer) {
        return customerRepository.findById(customer.getId())
                .map(existing -> {
                    existing.setFirstName(customer.getFirstName());
                    existing.setLastName(customer.getLastName());
                    existing.setDocumentType(customer.getDocumentType());
                    existing.setDocumentNumber(customer.getDocumentNumber());
                    existing.setPhone(customer.getPhone());
                    existing.setEmail(customer.getEmail());
                    existing.setBirthDate(customer.getBirthDate());
                    existing.setIsVerified(customer.getIsVerified());
                    existing.setState(customer.getState()); 
                    
                    // REQUISITO 1: Registrar Fecha de Edición
                    existing.setFechaEdicion(LocalDateTime.now());
                    
                    return customerRepository.save(existing);
                })
                .orElseThrow(() -> new RuntimeException("Customer not found with id " + customer.getId()));
    }

    // --- DELETE LÓGICO (PATCH) con Auditoría de Fecha ---
    @Override
    public Customer delete(Integer id) {
        return customerRepository.findById(id).map(customer -> {
            customer.setState("I");
            // REQUISITO 1: Registrar Fecha de Eliminación Lógica
            customer.setFechaEliminacion(LocalDateTime.now());
            customer.setFechaRestauracion(null); 
            
            return customerRepository.save(customer);
        }).orElseThrow(() -> new RuntimeException("Customer no encontrado"));
    }

    // --- RESTORE LÓGICO (PATCH) con Auditoría de Fecha ---
    @Override
    public Customer restore(Integer id) {
        return customerRepository.findById(id).map(customer -> {
            customer.setState("A");
            // REQUISITO 1: Registrar Fecha de Restauración Lógica
            customer.setFechaRestauracion(LocalDateTime.now());
            customer.setFechaEliminacion(null);
            
            return customerRepository.save(customer);
        }).orElseThrow(() -> new RuntimeException("Customer no encontrado"));
    }
    
    // --- DELETE FÍSICO (DELETE) ---
    @Override
    public void deletePermanently(Integer id) {
        customerRepository.deleteById(id);
    }
}