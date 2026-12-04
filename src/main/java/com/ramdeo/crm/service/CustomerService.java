package com.ramdeo.crm.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ramdeo.crm.exception.ResourceNotFoundException;
import com.ramdeo.crm.model.Customer;
import com.ramdeo.crm.repository.CustomerRepository;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id " + id));
    }

    @Transactional
    public Customer save(Customer customer) {
        return customerRepository.save(customer);
    }

    @Transactional
    public void deleteById(Long id) {
        Customer customer = findById(id);
        customerRepository.delete(customer);
    }

    @Transactional(readOnly = true)
    public boolean isEmailTaken(String email, Long id) {
        if (id == null) {
            return customerRepository.existsByEmail(email);
        }
        return customerRepository.existsByEmailAndIdNot(email, id);
    }
}