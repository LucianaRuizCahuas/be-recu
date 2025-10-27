package pe.edu.vallegrande.mybackend.service.impl;

import pe.edu.vallegrande.mybackend.model.Customer;
import pe.edu.vallegrande.mybackend.repository.CustomerRepository;
import pe.edu.vallegrande.mybackend.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Autowired
    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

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

    @Override
    public Customer save(Customer customer) {
        customer.setState("A"); // Activo por defecto
        customer.setIsVerified(false); // no verificado por defecto
        return customerRepository.save(customer);
    }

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
                    return customerRepository.save(existing);
                })
                .orElseThrow(() -> new RuntimeException("Customer not found with id " + customer.getId()));
    }

    @Override
    public Customer delete(Integer id) {
        return customerRepository.findById(id).map(customer -> {
            customer.setState("I");
            return customerRepository.save(customer);
        }).orElseThrow(() -> new RuntimeException("Customer no encontrado"));
    }

    @Override
    public Customer restore(Integer id) {
        return customerRepository.findById(id).map(customer -> {
            customer.setState("A");
            return customerRepository.save(customer);
        }).orElseThrow(() -> new RuntimeException("Customer no encontrado"));
    }
}
