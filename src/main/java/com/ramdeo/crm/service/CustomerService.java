package com.ramdeo.crm.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ramdeo.crm.exception.ResourceNotFoundException;
import com.ramdeo.crm.model.Customer;
import com.ramdeo.crm.repository.CustomerRepository;
import com.ramdeo.crm.model.CustomerStatus;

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
    public Customer update(Long id, Customer formData) {
        Customer existing = findById(id);
        existing.setFirstName(formData.getFirstName());
        existing.setLastName(formData.getLastName());
        existing.setEmail(formData.getEmail());
        existing.setPhone(formData.getPhone());
        existing.setCompany(formData.getCompany());
        existing.setStatus(formData.getStatus());
        return customerRepository.save(existing);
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

    @Transactional(readOnly = true)
    public List<Customer> search(String keyword, CustomerStatus status) {
        String cleanedKeyword = keyword == null ? "" : keyword.trim();
        return customerRepository.search(cleanedKeyword, status);
    }
}