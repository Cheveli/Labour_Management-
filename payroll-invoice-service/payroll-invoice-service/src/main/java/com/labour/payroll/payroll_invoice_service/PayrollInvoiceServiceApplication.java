package com.labour.payroll.payroll_invoice_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;


@EnableFeignClients(basePackages = "com.labour.payroll.payroll_invoice_service.service")
@SpringBootApplication
public class PayrollInvoiceServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(PayrollInvoiceServiceApplication.class, args);
	}

}
