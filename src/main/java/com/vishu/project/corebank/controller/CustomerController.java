package com.vishu.project.corebank.controller;

import com.vishu.project.corebank.dto.CreateCustomerRequest;
import com.vishu.project.corebank.dto.CustomerResponse;
import com.vishu.project.corebank.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
        return ResponseEntity.ok(CustomerResponse.from(customerService.createCustomer(
                request.getCustomerId(), request.getName(), request.getEmail())));
    }

    @GetMapping
    public List<CustomerResponse> getAll() {
        return customerService.getAllCustomers().stream()
                .map(CustomerResponse::from)
                .toList();
    }
}
