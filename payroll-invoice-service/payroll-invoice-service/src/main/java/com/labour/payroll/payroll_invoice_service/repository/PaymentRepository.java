package com.labour.payroll.payroll_invoice_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.labour.payroll.payroll_invoice_service.entity.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
