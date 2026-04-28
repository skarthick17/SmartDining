package com.smartdining.service;

import com.smartdining.entity.Customer;
import com.smartdining.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /**
     * ✅ Find existing customer by email.
     * If not found, create new one.
     */
    @Transactional
    public Customer findOrCreateCustomer(String name, String email) {
        return customerRepository.findByEmail(email)
                .orElseGet(() -> {
                    Customer newCustomer = new Customer();
                    newCustomer.setName(name);
                    newCustomer.setEmail(email);
                    return customerRepository.save(newCustomer);
                });
    }
}
