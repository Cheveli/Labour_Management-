package com.labour.payroll.payroll_invoice_service.controller;

import com.labour.payroll.payroll_invoice_service.dto.PaymentRequestDto;
import com.labour.payroll.payroll_invoice_service.dto.PaymentResponseDto;
import com.labour.payroll.payroll_invoice_service.dto.UpdatePaymentStatusRequestDto;
import com.labour.payroll.payroll_invoice_service.dto.ProjectWeeklyPayrollReportDto;
import com.labour.payroll.payroll_invoice_service.entity.Payment;
import com.labour.payroll.payroll_invoice_service.service.PaymentService;
import com.labour.payroll.payroll_invoice_service.service.PdfService;
import com.labour.payroll.payroll_invoice_service.service.ProjectWeeklyPayrollService;
import com.labour.payroll.payroll_invoice_service.service.ProjectWeeklyPayrollPdfService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payroll")
public class PaymentController {

    private final PaymentService paymentService;
    private final PdfService pdfService;
    private final ProjectWeeklyPayrollService projectWeeklyPayrollService;
    private final ProjectWeeklyPayrollPdfService projectWeeklyPayrollPdfService;

    public PaymentController(PaymentService paymentService, 
                           PdfService pdfService,
                           ProjectWeeklyPayrollService projectWeeklyPayrollService,
                           ProjectWeeklyPayrollPdfService projectWeeklyPayrollPdfService) {
        this.paymentService = paymentService;
        this.pdfService = pdfService;
        this.projectWeeklyPayrollService = projectWeeklyPayrollService;
        this.projectWeeklyPayrollPdfService = projectWeeklyPayrollPdfService;
    }

    @PostMapping("/preview")
    public ResponseEntity<PaymentResponseDto> previewPayment(@Valid @RequestBody PaymentRequestDto request) {
        PaymentResponseDto response = paymentService.previewPayment(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/create")
    public ResponseEntity<PaymentResponseDto> createPayment(@Valid @RequestBody PaymentRequestDto request) {
        PaymentResponseDto response = paymentService.createPayment(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponseDto> getPayment(@PathVariable Long paymentId) {
        PaymentResponseDto response = paymentService.getPayment(paymentId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{paymentId}/mark-paid")
    public ResponseEntity<PaymentResponseDto> markPaymentAsPaid(
            @PathVariable Long paymentId,
            @Valid @RequestBody UpdatePaymentStatusRequestDto request) {
        PaymentResponseDto response = paymentService.markAsPaid(paymentId, request);
        return ResponseEntity.ok(response);
    }

    // ===== INDIVIDUAL PAYMENT PDF =====
    @GetMapping("/{paymentId}/pdf")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long paymentId) {
        Payment payment = paymentService.getPaymentEntity(paymentId);
        byte[] pdfBytes = pdfService.generateInvoicePdf(payment);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        String filename = "invoice-" + paymentId + ".pdf";
        headers.setContentDispositionFormData(filename, filename);

        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }

    // ========== PROJECT WEEKLY PAYROLL ENDPOINTS ==========
    
    /**
     * Get JSON report for all workers in a specific project for a week
     * Example: GET /api/payroll/project-weekly/1/2025-12-08
     */
    @GetMapping("/project-weekly/{projectId}/{weekStartDate}")
    public ResponseEntity<ProjectWeeklyPayrollReportDto> getProjectWeeklyReport(
            @PathVariable Long projectId,
            @PathVariable String weekStartDate) {
        ProjectWeeklyPayrollReportDto report = projectWeeklyPayrollService.getProjectWeeklyPayroll(projectId, weekStartDate);
        return ResponseEntity.ok(report);
    }

    /**
     * Download PDF report for all workers in a specific project for a week
     * Example: GET /api/payroll/project-weekly/1/2025-12-08/pdf
     */
    @GetMapping("/project-weekly/{projectId}/{weekStartDate}/pdf")
    public ResponseEntity<byte[]> downloadProjectWeeklyPayrollPdf(
            @PathVariable Long projectId,
            @PathVariable String weekStartDate) {
        ProjectWeeklyPayrollReportDto report = projectWeeklyPayrollService.getProjectWeeklyPayroll(projectId, weekStartDate);
        byte[] pdfBytes = projectWeeklyPayrollPdfService.generateProjectWeeklyPayrollPdf(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        String filename = "project-" + projectId + "-week-" + weekStartDate + ".pdf";
        headers.setContentDispositionFormData(filename, filename);

        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }
}
