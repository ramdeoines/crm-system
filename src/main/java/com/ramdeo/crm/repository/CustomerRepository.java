package com.ramdeo.crm.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ramdeo.crm.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
}