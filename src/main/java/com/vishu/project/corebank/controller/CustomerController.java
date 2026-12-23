package com.vishu.project.corebank.controller;

import com.vishu.project.corebank.dto.CreateCustomerRequest;
import com.vishu.project.corebank.dto.CustomerResponse;
import com.vishu.project.corebank.exception.CustomerNotFoundException;
import com.vishu.project.corebank.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest request) {
        CustomerResponse created = CustomerResponse.from(
                customerService.createCustomer(request.getName(), request.getEmail()));
        return ResponseEntity.created(URI.create("/api/customers/" + created.customerId())).body(created);
    }

    @GetMapping
    public List<CustomerResponse> getAll() {
        return customerService.getAllCustomers().stream()
                .map(CustomerResponse::from)
                .toList();
    }

    @GetMapping("/{customerId}")
    public CustomerResponse getOne(@PathVariable String customerId) throws CustomerNotFoundException {
        return CustomerResponse.from(customerService.getCustomer(customerId));
    }
}
