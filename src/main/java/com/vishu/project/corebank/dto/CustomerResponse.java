package com.vishu.project.corebank.dto;

import com.vishu.project.corebank.model.Customer;

public record CustomerResponse(String customerId, String name, String email) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getCustomerId(), customer.getName(), customer.getEmail());
    }
}
