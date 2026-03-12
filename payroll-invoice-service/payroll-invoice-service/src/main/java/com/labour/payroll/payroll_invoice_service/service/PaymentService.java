package com.labour.payroll.payroll_invoice_service.service;

import com.labour.payroll.payroll_invoice_service.dto.AttendanceDtoFromCore;
import com.labour.payroll.payroll_invoice_service.dto.DailyPaymentDetailDto;
import com.labour.payroll.payroll_invoice_service.dto.PaymentRequestDto;
import com.labour.payroll.payroll_invoice_service.dto.PaymentResponseDto;
import com.labour.payroll.payroll_invoice_service.dto.UpdatePaymentStatusRequestDto;
import com.labour.payroll.payroll_invoice_service.dto.WorkerDtoFromCore;
import com.labour.payroll.payroll_invoice_service.entity.Payment;
import com.labour.payroll.payroll_invoice_service.entity.PaymentLineItem;
import com.labour.payroll.payroll_invoice_service.entity.PaymentMode;
import com.labour.payroll.payroll_invoice_service.entity.PaymentStatus;
import com.labour.payroll.payroll_invoice_service.exception.ResourceNotFoundException;
import com.labour.payroll.payroll_invoice_service.repository.PaymentLineItemRepository;
import com.labour.payroll.payroll_invoice_service.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class PaymentService {

    private final CoreLabourClient coreLabourClient;
    private final PaymentRepository paymentRepository;
    private final PaymentLineItemRepository paymentLineItemRepository;

    public PaymentService(CoreLabourClient coreLabourClient,
                          PaymentRepository paymentRepository,
                          PaymentLineItemRepository paymentLineItemRepository) {
        this.coreLabourClient = coreLabourClient;
        this.paymentRepository = paymentRepository;
        this.paymentLineItemRepository = paymentLineItemRepository;
    }

    public PaymentResponseDto previewPayment(PaymentRequestDto request) {
        CalculationResult calc = calculate(request);
        PaymentResponseDto response = buildResponseFromCalculation(calc);
        response.setStartDate(request.getStartDate());
        response.setEndDate(request.getEndDate());
        return response;
    }

    public PaymentResponseDto createPayment(PaymentRequestDto request) {
        CalculationResult calc = calculate(request);

        WorkerDtoFromCore worker = coreLabourClient.getWorkerById(request.getWorkerId());
        if (worker == null) {
            throw new ResourceNotFoundException("Worker not found: " + request.getWorkerId());
        }

        Payment payment = new Payment();
        payment.setWorkerId(calc.workerId);
        payment.setWorkerName(calc.workerName);
        payment.setWorkerPhone(worker.getPhoneNumber());
        payment.setStartDate(LocalDate.parse(request.getStartDate()));
        payment.setEndDate(LocalDate.parse(request.getEndDate()));
        payment.setPerDaySalary(calc.rate);
        payment.setTotalDays(calc.totalDays);
        payment.setTotalOvertimeAmount(calc.totalOvertimeAmount);
        payment.setTotalPayable(calc.totalPayable);
        payment.setStatus(PaymentStatus.DRAFT);
        payment.setMode(PaymentMode.NONE);
        payment.setRemarks(null);

        payment = paymentRepository.save(payment);

        List<PaymentLineItem> lineItems = new ArrayList<>();

        // OPTION B: do NOT save ABSENT days as line items
        for (DailyPaymentDetailDto day : calc.dailyDetails) {
            if ("ABSENT".equalsIgnoreCase(day.getStatus())) {
                // skip storing absent days; PDF will still show them as default
                continue;
            }

            PaymentLineItem li = new PaymentLineItem();
            li.setPayment(payment);
            li.setProjectId(day.getProjectId());
            li.setProjectName(day.getProjectName());
            li.setAmount(day.getTotalForDay());
            li.setAttendanceDate(LocalDate.parse(day.getAttendanceDate()));
            li.setStatus(day.getStatus());
            lineItems.add(li);
        }

        paymentLineItemRepository.saveAll(lineItems);
        payment.setLineItems(lineItems);

        PaymentResponseDto response = buildResponseFromCalculation(calc);
        response.setStartDate(request.getStartDate());
        response.setEndDate(request.getEndDate());
        response.setPaymentId(payment.getId());
        return response;
    }

    public Payment getPaymentEntity(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));
    }

    public PaymentResponseDto getPayment(Long paymentId) {
        Payment payment = getPaymentEntity(paymentId);

        PaymentResponseDto dto = new PaymentResponseDto();
        dto.setPaymentId(payment.getId());
        dto.setWorkerId(payment.getWorkerId());
        dto.setWorkerName(payment.getWorkerName());
        dto.setStartDate(payment.getStartDate().toString());
        dto.setEndDate(payment.getEndDate().toString());
        dto.setPerDaySalary(payment.getPerDaySalary());
        dto.setTotalDays(payment.getTotalDays());
        dto.setTotalOvertimeAmount(payment.getTotalOvertimeAmount());
        dto.setTotalPayable(payment.getTotalPayable());

        // rebuild dailyDetails from line items (worked days only)
        List<DailyPaymentDetailDto> dailyDetails = new ArrayList<>();
        if (payment.getLineItems() != null) {
            for (PaymentLineItem li : payment.getLineItems()) {
                DailyPaymentDetailDto day = new DailyPaymentDetailDto();
                day.setAttendanceDate(li.getAttendanceDate() != null ? li.getAttendanceDate().toString() : null);
                day.setProjectId(li.getProjectId());
                day.setProjectName(li.getProjectName());
                day.setStatus(li.getStatus());
                day.setDayAmount(null);
                day.setOvertimeAmount(null);
                day.setTotalForDay(li.getAmount());
                dailyDetails.add(day);
            }
        }
        dto.setDailyDetails(dailyDetails);

        return dto;
    }

    public PaymentResponseDto markAsPaid(Long paymentId, UpdatePaymentStatusRequestDto request) {
        Payment payment = getPaymentEntity(paymentId);

        PaymentMode mode;
        if ("CASH".equalsIgnoreCase(request.getMode())) {
            mode = PaymentMode.CASH;
        } else if ("ONLINE".equalsIgnoreCase(request.getMode())) {
            mode = PaymentMode.ONLINE;
        } else {
            throw new ResourceNotFoundException("Invalid payment mode: " + request.getMode() +
                    ". Allowed: CASH, ONLINE");
        }

        payment.setStatus(PaymentStatus.PAID);
        payment.setMode(mode);
        payment.setRemarks(request.getRemarks());
        paymentRepository.save(payment);

        PaymentResponseDto dto = new PaymentResponseDto();
        dto.setPaymentId(payment.getId());
        dto.setWorkerId(payment.getWorkerId());
        dto.setWorkerName(payment.getWorkerName());
        dto.setStartDate(payment.getStartDate().toString());
        dto.setEndDate(payment.getEndDate().toString());
        dto.setPerDaySalary(payment.getPerDaySalary());
        dto.setTotalDays(payment.getTotalDays());
        dto.setTotalOvertimeAmount(payment.getTotalOvertimeAmount());
        dto.setTotalPayable(payment.getTotalPayable());
        dto.setDailyDetails(new ArrayList<>());
        return dto;
    }

    private CalculationResult calculate(PaymentRequestDto request) {
        WorkerDtoFromCore worker = coreLabourClient.getWorkerById(request.getWorkerId());
        if (worker == null) {
            throw new ResourceNotFoundException("Worker not found: " + request.getWorkerId());
        }

        Set<LocalDate> absentSet = request.getAbsentDates() != null
                ? request.getAbsentDates().stream().map(LocalDate::parse).collect(Collectors.toSet())
                : new HashSet<>();

        List<AttendanceDtoFromCore> attendanceList =
                coreLabourClient.getAttendanceForWorker(
                        request.getWorkerId(),
                        request.getStartDate(),
                        request.getEndDate()
                );

        Map<LocalDate, AttendanceDtoFromCore> attendanceMap = attendanceList.stream()
                .collect(Collectors.toMap(
                        att -> LocalDate.parse(att.getAttendanceDate()),
                        att -> att
                ));

        List<LocalDate> allDates = getDateRange(request.getStartDate(), request.getEndDate());

        double rate = worker.getPerDaySalary() != null ? worker.getPerDaySalary() : 0.0;
        double totalDays = 0.0;
        double totalOvertimeAmount = 0.0;
        double totalPayable = 0.0;
        List<DailyPaymentDetailDto> dailyDetails = new ArrayList<>();

        for (LocalDate date : allDates) {
            if (absentSet.contains(date)) {
                dailyDetails.add(createAbsentDay(date));
                continue;
            }

            AttendanceDtoFromCore att = attendanceMap.get(date);
            if (att != null) {
                double factor;
                if ("FULL_DAY".equalsIgnoreCase(att.getStatus())) {
                    factor = 1.0;
                } else if ("HALF_DAY".equalsIgnoreCase(att.getStatus())) {
                    factor = 0.5;
                } else {
                    factor = 0.0;
                }

                double dayAmount = rate * factor;
                double overtime = att.getOvertimeAmount() != null ? att.getOvertimeAmount() : 0.0;
                double totalForDay = dayAmount + overtime;

                totalDays += factor;
                totalOvertimeAmount += overtime;
                totalPayable += totalForDay;

                DailyPaymentDetailDto dayDto = new DailyPaymentDetailDto();
                dayDto.setAttendanceDate(date.toString());
                dayDto.setProjectId(att.getProjectId());
                dayDto.setProjectName(att.getProjectName());
                dayDto.setStatus(att.getStatus());
                dayDto.setDayAmount(dayAmount);
                dayDto.setOvertimeAmount(overtime);
                dayDto.setTotalForDay(totalForDay);
                dailyDetails.add(dayDto);
            } else {
                dailyDetails.add(createAbsentDay(date));
            }
        }

        CalculationResult cr = new CalculationResult();
        cr.workerId = worker.getId();
        cr.workerName = worker.getFullName();
        cr.rate = rate;
        cr.totalDays = totalDays;
        cr.totalOvertimeAmount = totalOvertimeAmount;
        cr.totalPayable = totalPayable;
        cr.dailyDetails = dailyDetails;
        return cr;
    }

    private List<LocalDate> getDateRange(String startDate, String endDate) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        LocalDate d = start;
        while (!d.isAfter(end)) {
            dates.add(d);
            d = d.plusDays(1);
        }
        return dates;
    }

    private DailyPaymentDetailDto createAbsentDay(LocalDate date) {
        DailyPaymentDetailDto absent = new DailyPaymentDetailDto();
        absent.setAttendanceDate(date.toString());
        absent.setProjectId(null);
        absent.setProjectName(null);
        absent.setStatus("ABSENT");
        absent.setDayAmount(0.0);
        absent.setOvertimeAmount(0.0);
        absent.setTotalForDay(0.0);
        return absent;
    }

    private PaymentResponseDto buildResponseFromCalculation(CalculationResult calc) {
        PaymentResponseDto response = new PaymentResponseDto();
        response.setPaymentId(null);
        response.setWorkerId(calc.workerId);
        response.setWorkerName(calc.workerName);
        response.setStartDate(null);
        response.setEndDate(null);
        response.setPerDaySalary(calc.rate);
        response.setTotalDays(calc.totalDays);
        response.setTotalOvertimeAmount(calc.totalOvertimeAmount);
        response.setTotalPayable(calc.totalPayable);
        response.setDailyDetails(calc.dailyDetails);
        return response;
    }

    private static class CalculationResult {
        Long workerId;
        String workerName;
        double rate;
        double totalDays;
        double totalOvertimeAmount;
        double totalPayable;
        List<DailyPaymentDetailDto> dailyDetails;
    }
}
