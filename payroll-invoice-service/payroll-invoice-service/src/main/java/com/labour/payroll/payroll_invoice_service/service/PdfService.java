package com.labour.payroll.payroll_invoice_service.service;

import com.labour.payroll.payroll_invoice_service.constant.CompanyConstants;
import com.labour.payroll.payroll_invoice_service.dto.CompanyInfoDto;
import com.labour.payroll.payroll_invoice_service.entity.Payment;
import com.labour.payroll.payroll_invoice_service.entity.PaymentLineItem;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class PdfService {

    // Professional color scheme
    private static final Color PRIMARY_COLOR = new Color(30, 70, 100); // Dark blue
    private static final Color ACCENT_COLOR = new Color(70, 130, 180); // Steel blue
    private static final Color SUCCESS_COLOR = new Color(34, 139, 34); // Forest green
    private static final Color WARNING_COLOR = new Color(255, 140, 0); // Dark orange
    private static final Color LIGHT_BG = new Color(248, 249, 250);
    private static final Color BORDER_COLOR = new Color(220, 220, 220);

    public byte[] generateInvoicePdf(Payment payment) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 50, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            // Professional Company Header
            addProfessionalHeader(document, "PAYMENT INVOICE");

            // Worker Information Section
            addWorkerInfoSection(document, payment);

            // Summary Cards
            addSummaryCards(document, payment);

            // Attendance Details Table
            addAttendanceTable(document, payment);

            // Professional Footer
            addProfessionalFooter(document);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF: " + e.getMessage(), e);
        }
    }

    private void addProfessionalHeader(Document document) throws DocumentException {
        addProfessionalHeader(document, "PAYMENT INVOICE");
    }

    private void addProfessionalHeader(Document document, String documentType) throws DocumentException {
        CompanyInfoDto company = CompanyConstants.COMPANY_INFO;

        // Header background table
        PdfPTable headerTable = new PdfPTable(1);
        headerTable.setWidthPercentage(100);
        headerTable.setSpacingAfter(25);

        PdfPCell headerCell = new PdfPCell();
        headerCell.setBackgroundColor(PRIMARY_COLOR);
        headerCell.setPadding(20);
        headerCell.setBorder(0);

        // Company Name
        Font companyFont = new Font(Font.HELVETICA, 24, Font.BOLD);
        companyFont.setColor(Color.WHITE);
        Paragraph companyName = new Paragraph(company.getCompanyName(), companyFont);
        companyName.setAlignment(Element.ALIGN_CENTER);
        companyName.setSpacingAfter(8);

        // Document Type
        Font docTypeFont = new Font(Font.HELVETICA, 14, Font.NORMAL);
        docTypeFont.setColor(new Color(200, 220, 255));
        Paragraph docType = new Paragraph(documentType, docTypeFont);
        docType.setAlignment(Element.ALIGN_CENTER);
        docType.setSpacingAfter(12);

        // Owner Info
        Font ownerFont = new Font(Font.HELVETICA, 11, Font.NORMAL);
        ownerFont.setColor(new Color(220, 230, 240));
        Paragraph ownerInfo = new Paragraph(
            company.getOwnerName() + " | Phone: " + company.getOwnerPhone(),
            ownerFont
        );
        ownerInfo.setAlignment(Element.ALIGN_CENTER);
        ownerInfo.setSpacingAfter(6);

        // Address
        Font addressFont = new Font(Font.HELVETICA, 10, Font.NORMAL);
        addressFont.setColor(new Color(200, 210, 220));
        Paragraph address = new Paragraph(company.getAddress(), addressFont);
        address.setAlignment(Element.ALIGN_CENTER);

        headerCell.addElement(companyName);
        headerCell.addElement(docType);
        headerCell.addElement(ownerInfo);
        headerCell.addElement(address);
        headerTable.addCell(headerCell);

        document.add(headerTable);
    }

    private void addWorkerInfoSection(Document document, Payment payment) throws DocumentException {
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingAfter(20);
        float[] widths = {1.5f, 1f};
        infoTable.setWidths(widths);

        // Left: Worker Details
        PdfPCell workerCell = new PdfPCell();
        workerCell.setPadding(15);
        workerCell.setBorder(0);
        workerCell.setBackgroundColor(LIGHT_BG);

        Font labelFont = new Font(Font.HELVETICA, 9, Font.BOLD);
        labelFont.setColor(new Color(100, 100, 100));
        Font valueFont = new Font(Font.HELVETICA, 12, Font.NORMAL);
        valueFont.setColor(PRIMARY_COLOR);

        Paragraph workerLabel = new Paragraph("Worker Name:", labelFont);
        workerLabel.setSpacingAfter(4);
        Paragraph workerName = new Paragraph(payment.getWorkerName(), valueFont);
        workerName.setSpacingAfter(12);

        String phone = payment.getWorkerPhone() != null ? payment.getWorkerPhone() : "N/A";
        Paragraph phoneLabel = new Paragraph("Phone Number:", labelFont);
        phoneLabel.setSpacingAfter(4);
        Paragraph phoneValue = new Paragraph(phone, valueFont);

        workerCell.addElement(workerLabel);
        workerCell.addElement(workerName);
        workerCell.addElement(phoneLabel);
        workerCell.addElement(phoneValue);
        infoTable.addCell(workerCell);

        // Right: Payment Period
        PdfPCell periodCell = new PdfPCell();
        periodCell.setPadding(15);
        periodCell.setBorder(0);
        periodCell.setBackgroundColor(LIGHT_BG);

        String dateRange = formatDateWithOrdinal(payment.getStartDate()) + " to " +
                          formatDateWithOrdinal(payment.getEndDate());
        Paragraph periodLabel = new Paragraph("Payment Period:", labelFont);
        periodLabel.setSpacingAfter(4);
        Paragraph periodValue = new Paragraph(dateRange, valueFont);
        periodValue.setSpacingAfter(12);

        String invoiceDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM, yyyy"));
        Paragraph invoiceLabel = new Paragraph("Invoice Date:", labelFont);
        invoiceLabel.setSpacingAfter(4);
        Paragraph invoiceValue = new Paragraph(invoiceDate, valueFont);

        periodCell.addElement(periodLabel);
        periodCell.addElement(periodValue);
        periodCell.addElement(invoiceLabel);
        periodCell.addElement(invoiceValue);
        infoTable.addCell(periodCell);

        document.add(infoTable);
    }

    private void addSummaryCards(Document document, Payment payment) throws DocumentException {
        PdfPTable summaryTable = new PdfPTable(4);
        summaryTable.setWidthPercentage(100);
        summaryTable.setSpacingAfter(25);
        float[] widths = {1f, 1f, 1f, 1f};
        summaryTable.setWidths(widths);

        // Total Days
        addSummaryCard(summaryTable, "Total Days", 
            String.format("%.1f", payment.getTotalDays() != null ? payment.getTotalDays() : 0),
            ACCENT_COLOR);

        // Per Day Salary
        addSummaryCard(summaryTable, "Per Day Salary",
            "₹ " + String.format("%.2f", payment.getPerDaySalary() != null ? payment.getPerDaySalary() : 0),
            new Color(100, 149, 237));

        // Overtime
        addSummaryCard(summaryTable, "Overtime Amount",
            "₹ " + String.format("%.2f", payment.getTotalOvertimeAmount() != null ? payment.getTotalOvertimeAmount() : 0),
            SUCCESS_COLOR);

        // Total Payable
        addSummaryCard(summaryTable, "Total Payable",
            "₹ " + String.format("%.2f", payment.getTotalPayable() != null ? payment.getTotalPayable() : 0),
            WARNING_COLOR);

        document.add(summaryTable);
    }

    private void addSummaryCard(PdfPTable table, String label, String value, Color bgColor) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(bgColor);
        cell.setPadding(15);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorderWidth(0);
        cell.setBorderWidthBottom(3);
        cell.setBorderColorBottom(PRIMARY_COLOR);

        Font labelFont = new Font(Font.HELVETICA, 9, Font.BOLD);
        labelFont.setColor(Color.WHITE);
        Font valueFont = new Font(Font.HELVETICA, 16, Font.BOLD);
        valueFont.setColor(Color.WHITE);

        Paragraph labelPara = new Paragraph(label, labelFont);
        labelPara.setAlignment(Element.ALIGN_CENTER);
        labelPara.setSpacingAfter(6);
        Paragraph valuePara = new Paragraph(value, valueFont);
        valuePara.setAlignment(Element.ALIGN_CENTER);

        cell.addElement(labelPara);
        cell.addElement(valuePara);
        table.addCell(cell);
    }

    private void addAttendanceTable(Document document, Payment payment) throws DocumentException {
        Font tableTitleFont = new Font(Font.HELVETICA, 14, Font.BOLD);
        tableTitleFont.setColor(PRIMARY_COLOR);
        Paragraph tableTitle = new Paragraph("Daily Attendance Details", tableTitleFont);
        tableTitle.setSpacingBefore(10);
        tableTitle.setSpacingAfter(12);
        document.add(tableTitle);

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setSpacingBefore(5f);
        table.setSpacingAfter(15f);
        float[] columnWidths = {1.3f, 1.2f, 2.2f, 1.5f, 1.3f};
        table.setWidths(columnWidths);

        // Headers
        addTableHeader(table, "Date");
        addTableHeader(table, "Day");
        addTableHeader(table, "Project");
        addTableHeader(table, "Status");
        addTableHeader(table, "Amount (₹)");

        Map<LocalDate, DailyRowData> dailyMap = buildDailyMap(payment);
        LocalDate current = payment.getStartDate();
        double totalAmount = 0.0;
        int rowCount = 0;

        while (!current.isAfter(payment.getEndDate())) {
            DailyRowData dayData = dailyMap.getOrDefault(
                current,
                new DailyRowData("Absent", "—", 0.0)
            );

            Color rowColor = rowCount % 2 == 0 ? LIGHT_BG : Color.WHITE;
            String dateStr = formatDate(current);
            String dayOfWeek = getDayOfWeekName(current);

            addTableCellWithColor(table, dateStr, rowColor);
            addTableCellWithColor(table, dayOfWeek, rowColor);
            addTableCellWithColor(table, dayData.projectName != null ? dayData.projectName : "—", rowColor);
            addTableCellWithColor(table, dayData.status, rowColor);
            addTableCellWithColor(table, String.format("%.2f", dayData.amount), rowColor);

            totalAmount += dayData.amount;
            current = current.plusDays(1);
            rowCount++;
        }

        // Total Row
        Font totalFont = new Font(Font.HELVETICA, 11, Font.BOLD);
        totalFont.setColor(Color.WHITE);

        PdfPCell totalLabelCell = new PdfPCell(new Phrase("TOTAL", totalFont));
        totalLabelCell.setColspan(4);
        totalLabelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalLabelCell.setBackgroundColor(ACCENT_COLOR);
        totalLabelCell.setPadding(10);
        totalLabelCell.setBorderWidth(0);
        totalLabelCell.setBorderWidthTop(2);
        totalLabelCell.setBorderColorTop(PRIMARY_COLOR);
        table.addCell(totalLabelCell);

        PdfPCell totalAmountCell = new PdfPCell(new Phrase(String.format("₹ %.2f", totalAmount), totalFont));
        totalAmountCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        totalAmountCell.setBackgroundColor(ACCENT_COLOR);
        totalAmountCell.setPadding(10);
        totalAmountCell.setBorderWidth(0);
        totalAmountCell.setBorderWidthTop(2);
        totalAmountCell.setBorderColorTop(PRIMARY_COLOR);
        table.addCell(totalAmountCell);

        document.add(table);
    }

    private void addTableHeader(PdfPTable table, String text) {
        Font headerFont = new Font(Font.HELVETICA, 10, Font.BOLD);
        headerFont.setColor(Color.WHITE);
        PdfPCell cell = new PdfPCell(new Phrase(text, headerFont));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(ACCENT_COLOR);
        cell.setMinimumHeight(30);
        cell.setPadding(10);
        cell.setBorderWidth(0);
        cell.setBorderWidthBottom(2);
        cell.setBorderColorBottom(PRIMARY_COLOR);
        table.addCell(cell);
    }

    private void addTableCellWithColor(PdfPTable table, String text, Color backgroundColor) {
        Font cellFont = new Font(Font.HELVETICA, 9);
        cellFont.setColor(PRIMARY_COLOR);
        PdfPCell cell = new PdfPCell(new Phrase(text, cellFont));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(backgroundColor);
        cell.setMinimumHeight(22);
        cell.setPadding(8);
        cell.setBorderWidth(0);
        cell.setBorderWidthBottom(1);
        cell.setBorderColorBottom(BORDER_COLOR);
        table.addCell(cell);
    }

    private void addProfessionalFooter(Document document) throws DocumentException {
        document.add(Chunk.NEWLINE);
        
        // Separator line
        PdfPTable separator = new PdfPTable(1);
        separator.setWidthPercentage(100);
        PdfPCell sepCell = new PdfPCell();
        sepCell.setBorder(0);
        sepCell.setBorderWidthTop(1);
        sepCell.setBorderColorTop(BORDER_COLOR);
        sepCell.setPadding(0);
        separator.addCell(sepCell);
        document.add(separator);

        // Footer text
        Font footerFont = new Font(Font.HELVETICA, 8, Font.ITALIC);
        footerFont.setColor(new Color(150, 150, 150));
        
        String generatedTime = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")
        );
        
        Paragraph footer = new Paragraph(
            "Generated by SS Constructions Payroll System | " + generatedTime,
            footerFont
        );
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(8);
        document.add(footer);
    }

    private Map<LocalDate, DailyRowData> buildDailyMap(Payment payment) {
        Map<LocalDate, DailyRowData> map = new HashMap<>();
        if (payment.getLineItems() != null) {
            for (PaymentLineItem li : payment.getLineItems()) {
                if (li.getAttendanceDate() == null) continue;
                String statusLabel = convertStatus(
                    li.getStatus(),
                    li.getAmount(),
                    payment.getPerDaySalary()
                );
                double amount = li.getAmount() != null ? li.getAmount() : 0.0;
                String project = li.getProjectName() != null ? li.getProjectName() : "—";
                map.put(li.getAttendanceDate(), new DailyRowData(statusLabel, project, amount));
            }
        }
        return map;
    }

    private String convertStatus(String status, Double amount, Double perDaySalary) {
        if (status == null || "ABSENT".equalsIgnoreCase(status)) {
            return "Absent";
        }
        if ("FULL_DAY".equalsIgnoreCase(status)) {
            if (amount != null && perDaySalary != null && amount > perDaySalary) {
                return "Full Day + OT";
            }
            return "Full Day";
        }
        if ("HALF_DAY".equalsIgnoreCase(status)) {
            return "Half Day";
        }
        return status;
    }

    private String formatDate(LocalDate date) {
        int day = date.getDayOfMonth();
        String suffix = getOrdinalSuffix(day);
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMM");
        return date.format(monthFormatter) + " " + day + suffix;
    }

    private String formatDateWithOrdinal(LocalDate date) {
        int day = date.getDayOfMonth();
        String suffix = getOrdinalSuffix(day);
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMMM");
        return date.format(monthFormatter) + " " + day + suffix + ", " + date.getYear();
    }

    private String getOrdinalSuffix(int day) {
        if (day >= 11 && day <= 13) {
            return "th";
        }
        switch (day % 10) {
            case 1: return "st";
            case 2: return "nd";
            case 3: return "rd";
            default: return "th";
        }
    }

    private String getDayOfWeekName(LocalDate date) {
        DayOfWeek dow = date.getDayOfWeek();
        String full = dow.toString().toLowerCase();
        return full.substring(0, 1).toUpperCase() + full.substring(1);
    }

    private static class DailyRowData {
        String status;
        String projectName;
        double amount;

        DailyRowData(String status, String projectName, double amount) {
            this.status = status;
            this.projectName = projectName;
            this.amount = amount;
        }
    }
}
