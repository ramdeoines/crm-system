package com.ramdeo.crm.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ramdeo.crm.model.Customer;
import com.ramdeo.crm.model.CustomerStatus;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    @Query("""
            SELECT c FROM Customer c
            WHERE (:keyword = ''
                   OR LOWER(c.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.company) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:status IS NULL OR c.status = :status)
            ORDER BY c.lastName, c.firstName
            """)
    List<Customer> search(@Param("keyword") String keyword,
                          @Param("status") CustomerStatus status);
}