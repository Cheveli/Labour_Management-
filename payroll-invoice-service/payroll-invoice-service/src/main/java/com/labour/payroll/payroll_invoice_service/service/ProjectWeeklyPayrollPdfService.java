package com.labour.payroll.payroll_invoice_service.service;

import com.labour.payroll.payroll_invoice_service.constant.CompanyConstants;
import com.labour.payroll.payroll_invoice_service.dto.CompanyInfoDto;
import com.labour.payroll.payroll_invoice_service.dto.ProjectWeeklyPayrollReportDto;
import com.labour.payroll.payroll_invoice_service.dto.WorkerWeeklyRowDto;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class ProjectWeeklyPayrollPdfService {

    // Professional color scheme (consistent with PdfService)
    private static final Color PRIMARY_COLOR = new Color(30, 70, 100);
    private static final Color ACCENT_COLOR = new Color(70, 130, 180);
    private static final Color SUCCESS_COLOR = new Color(34, 139, 34);
    private static final Color WARNING_COLOR = new Color(255, 140, 0);
    private static final Color LIGHT_BG = new Color(248, 249, 250);
    private static final Color BORDER_COLOR = new Color(220, 220, 220);

    public byte[] generateProjectWeeklyPayrollPdf(ProjectWeeklyPayrollReportDto report) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4.rotate(), 40, 40, 50, 40);
            PdfWriter.getInstance(document, baos);
            document.open();

            // Professional Company Header
            addProfessionalHeader(document, "WEEKLY PAYROLL REPORT");

            // Project and Week Information
            addProjectInfoSection(document, report);

            // Weekly Payroll Table
            addWeeklyPayrollTable(document, report);

            // Professional Footer
            addProfessionalFooter(document);

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating project weekly payroll PDF: " + e.getMessage(), e);
        }
    }

    private void addProfessionalHeader(Document document, String documentType) throws DocumentException {
        CompanyInfoDto company = CompanyConstants.COMPANY_INFO;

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

    private void addProjectInfoSection(Document document, ProjectWeeklyPayrollReportDto report) throws DocumentException {
        PdfPTable infoTable = new PdfPTable(3);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingAfter(20);
        float[] widths = {1.5f, 1f, 1f};
        infoTable.setWidths(widths);

        // Project Name
        PdfPCell projectCell = new PdfPCell();
        projectCell.setPadding(15);
        projectCell.setBorder(0);
        projectCell.setBackgroundColor(LIGHT_BG);

        Font labelFont = new Font(Font.HELVETICA, 9, Font.BOLD);
        labelFont.setColor(new Color(100, 100, 100));
        Font valueFont = new Font(Font.HELVETICA, 12, Font.BOLD);
        valueFont.setColor(PRIMARY_COLOR);

        Paragraph projectLabel = new Paragraph("Project Name:", labelFont);
        projectLabel.setSpacingAfter(4);
        Paragraph projectName = new Paragraph(report.getProjectName(), valueFont);

        projectCell.addElement(projectLabel);
        projectCell.addElement(projectName);
        infoTable.addCell(projectCell);

        // Week Number
        PdfPCell weekCell = new PdfPCell();
        weekCell.setPadding(15);
        weekCell.setBorder(0);
        weekCell.setBackgroundColor(LIGHT_BG);

        Paragraph weekLabel = new Paragraph("Week:", labelFont);
        weekLabel.setSpacingAfter(4);
        Paragraph weekValue = new Paragraph(report.getWeekNumber(), valueFont);

        weekCell.addElement(weekLabel);
        weekCell.addElement(weekValue);
        infoTable.addCell(weekCell);

        // Week Duration
        PdfPCell durationCell = new PdfPCell();
        durationCell.setPadding(15);
        durationCell.setBorder(0);
        durationCell.setBackgroundColor(LIGHT_BG);

        Paragraph durationLabel = new Paragraph("Period:", labelFont);
        durationLabel.setSpacingAfter(4);
        Paragraph durationValue = new Paragraph(report.getWeekDuration(), valueFont);

        durationCell.addElement(durationLabel);
        durationCell.addElement(durationValue);
        infoTable.addCell(durationCell);

        document.add(infoTable);
    }

    private void addWeeklyPayrollTable(Document document, ProjectWeeklyPayrollReportDto report) throws DocumentException {
        PdfPTable table = new PdfPTable(10);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);
        table.setSpacingAfter(15f);
        float[] columnWidths = {0.5f, 2.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.2f};
        table.setWidths(columnWidths);
        table.setHeaderRows(1);

        // Headers
        addTableHeader(table, "S.No");
        addTableHeader(table, "Worker Name");
        addTableHeader(table, "Sun");
        addTableHeader(table, "Mon");
        addTableHeader(table, "Tue");
        addTableHeader(table, "Wed");
        addTableHeader(table, "Thu");
        addTableHeader(table, "Fri");
        addTableHeader(table, "Sat");
        addTableHeader(table, "Total (₹)");

        // Data rows
        int rowNumber = 1;
        double grandTotal = 0.0;
        int rowCount = 0;

        for (WorkerWeeklyRowDto row : report.getWorkerRows()) {
            Color rowColor = rowCount % 2 == 0 ? LIGHT_BG : Color.WHITE;

            // Serial Number
            addTableCellWithColor(table, String.valueOf(rowNumber++), rowColor);

            // Worker Name (Bold)
            Font workerNameFont = new Font(Font.HELVETICA, 10, Font.BOLD);
            workerNameFont.setColor(PRIMARY_COLOR);
            PdfPCell nameCell = new PdfPCell(new Phrase(row.getWorkerName(), workerNameFont));
            nameCell.setHorizontalAlignment(Element.ALIGN_LEFT);
            nameCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            nameCell.setBackgroundColor(rowColor);
            nameCell.setMinimumHeight(24);
            nameCell.setPadding(8);
            nameCell.setBorderWidth(0);
            nameCell.setBorderWidthBottom(1);
            nameCell.setBorderColorBottom(BORDER_COLOR);
            table.addCell(nameCell);

            // Days of week
            addTableCellWithColor(table, formatAmountOrAbsent(row.getSunday()), rowColor);
            addTableCellWithColor(table, formatAmountOrAbsent(row.getMonday()), rowColor);
            addTableCellWithColor(table, formatAmountOrAbsent(row.getTuesday()), rowColor);
            addTableCellWithColor(table, formatAmountOrAbsent(row.getWednesday()), rowColor);
            addTableCellWithColor(table, formatAmountOrAbsent(row.getThursday()), rowColor);
            addTableCellWithColor(table, formatAmountOrAbsent(row.getFriday()), rowColor);
            addTableCellWithColor(table, formatAmountOrAbsent(row.getSaturday()), rowColor);

            // Weekly Total (Highlighted)
            Font totalFont = new Font(Font.HELVETICA, 10, Font.BOLD);
            totalFont.setColor(Color.WHITE);
            PdfPCell weeklyTotalCell = new PdfPCell(
                new Phrase(String.format("₹ %.2f", row.getWeeklyTotal()), totalFont)
            );
            weeklyTotalCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            weeklyTotalCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            weeklyTotalCell.setBackgroundColor(ACCENT_COLOR);
            weeklyTotalCell.setMinimumHeight(24);
            weeklyTotalCell.setPadding(8);
            weeklyTotalCell.setBorderWidth(0);
            weeklyTotalCell.setBorderWidthBottom(1);
            weeklyTotalCell.setBorderColorBottom(PRIMARY_COLOR);
            table.addCell(weeklyTotalCell);

            grandTotal += row.getWeeklyTotal();
            rowCount++;
        }

        // Grand Total Row
        addGrandTotalRow(table, grandTotal);

        document.add(table);
    }

    private void addTableHeader(PdfPTable table, String text) {
        Font headerFont = new Font(Font.HELVETICA, 10, Font.BOLD);
        headerFont.setColor(Color.WHITE);
        PdfPCell cell = new PdfPCell(new Phrase(text, headerFont));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(ACCENT_COLOR);
        cell.setMinimumHeight(32);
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
        cell.setMinimumHeight(24);
        cell.setPadding(8);
        cell.setBorderWidth(0);
        cell.setBorderWidthBottom(1);
        cell.setBorderColorBottom(BORDER_COLOR);
        table.addCell(cell);
    }

    private void addGrandTotalRow(PdfPTable table, double grandTotal) {
        Font grandTotalFont = new Font(Font.HELVETICA, 11, Font.BOLD);
        grandTotalFont.setColor(Color.WHITE);

        // S.No (empty)
        PdfPCell grandSnoCell = new PdfPCell(new Phrase("", grandTotalFont));
        grandSnoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        grandSnoCell.setBackgroundColor(WARNING_COLOR);
        grandSnoCell.setMinimumHeight(30);
        grandSnoCell.setPadding(10);
        grandSnoCell.setBorderWidth(0);
        grandSnoCell.setBorderWidthTop(2);
        grandSnoCell.setBorderColorTop(PRIMARY_COLOR);
        table.addCell(grandSnoCell);

        // TOTAL label
        PdfPCell grandLabelCell = new PdfPCell(new Phrase("GRAND TOTAL", grandTotalFont));
        grandLabelCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        grandLabelCell.setBackgroundColor(WARNING_COLOR);
        grandLabelCell.setMinimumHeight(30);
        grandLabelCell.setPadding(10);
        grandLabelCell.setBorderWidth(0);
        grandLabelCell.setBorderWidthTop(2);
        grandLabelCell.setBorderColorTop(PRIMARY_COLOR);
        table.addCell(grandLabelCell);

        // 7 empty cells for days
        for (int i = 0; i < 7; i++) {
            PdfPCell emptyCell = new PdfPCell(new Phrase("", grandTotalFont));
            emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            emptyCell.setBackgroundColor(WARNING_COLOR);
            emptyCell.setMinimumHeight(30);
            emptyCell.setPadding(10);
            emptyCell.setBorderWidth(0);
            emptyCell.setBorderWidthTop(2);
            emptyCell.setBorderColorTop(PRIMARY_COLOR);
            table.addCell(emptyCell);
        }

        // Grand Total amount
        PdfPCell grandTotalCell = new PdfPCell(
            new Phrase(String.format("₹ %.2f", grandTotal), grandTotalFont)
        );
        grandTotalCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        grandTotalCell.setBackgroundColor(WARNING_COLOR);
        grandTotalCell.setMinimumHeight(30);
        grandTotalCell.setPadding(10);
        grandTotalCell.setBorderWidth(0);
        grandTotalCell.setBorderWidthTop(2);
        grandTotalCell.setBorderColorTop(PRIMARY_COLOR);
        table.addCell(grandTotalCell);
    }

    private String formatAmountOrAbsent(Double amount) {
        if (amount == null || amount == 0) {
            return "—";
        }
        return String.format("₹ %.0f", amount);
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
}
