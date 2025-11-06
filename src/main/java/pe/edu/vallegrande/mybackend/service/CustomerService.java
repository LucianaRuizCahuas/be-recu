package pe.edu.vallegrande.mybackend.service;

import pe.edu.vallegrande.mybackend.model.Customer;
import java.util.List;
import java.util.Optional;

public interface CustomerService {

    List<Customer> findAll();

    Optional<Customer> findById(Integer id);

    List<Customer> findByState(String state);

    Customer save(Customer customer);

    Customer update(Customer customer);

    Customer delete(Integer id);

    Customer restore(Integer id);

    void deletePermanently(Integer id);
}
