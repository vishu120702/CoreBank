package com.vishu.project.corebank.service;

import com.vishu.project.corebank.exception.CustomerNotFoundException;
import com.vishu.project.corebank.model.Customer;
import com.vishu.project.corebank.repository.CustomerRepository;
import com.vishu.project.corebank.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final IdGenerator idGenerator;

    public CustomerService(CustomerRepository customerRepository, IdGenerator idGenerator) {
        this.customerRepository = customerRepository;
        this.idGenerator = idGenerator;
    }

    public Customer createCustomer(String name, String email) {
        Customer customer = new Customer(idGenerator.nextCustomerId(), name, email);
        return customerRepository.save(customer);
    }

    public Customer getCustomer(String customerId) throws CustomerNotFoundException {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
}
