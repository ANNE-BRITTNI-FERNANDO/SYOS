package com.syos.factory;

import com.syos.model.Bill;
import com.syos.repository.BillItemRepository;
import com.syos.repository.BillRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Factory class for creating various reports.
 * Implements Factory Method pattern.
 * This provides a centralized way to generate different types of reports
 * without clients needing to know the specific report generation logic.
 */
public class ReportFactory {
    
    private static ReportFactory instance;
    
    private final BillRepository billRepository;
    private final BillItemRepository billItemRepository;
    
    // Private constructor to prevent direct instantiation
    private ReportFactory() {
        DAOFactory daoFactory = DAOFactory.getInstance();
        this.billRepository = daoFactory.getBillRepository();
        this.billItemRepository = daoFactory.getBillItemRepository();
    }
    
    /**
     * Get the singleton instance of ReportFactory.
     * Thread-safe lazy initialization.
     * @return ReportFactory instance
     */
    public static synchronized ReportFactory getInstance() {
        if (instance == null) {
            instance = new ReportFactory();
        }
        return instance;
    }
    
    /**
     * Generate a daily sales report.
     * @param date the date for the report
     * @return DailySalesReport object
     */
    public DailySalesReport createDailySalesReport(LocalDate date) {
        List<Bill> bills = billRepository.findByDate(date);
        BigDecimal totalSales = billRepository.getTotalSales(date, date);
        
        return new DailySalesReport(date, bills, totalSales);
    }
    
    /**
     * Generate a monthly sales report.
     * @param year the year
     * @param month the month (1-12)
     * @return MonthlySalesReport object
     */
    public MonthlySalesReport createMonthlySalesReport(int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        
        List<Bill> bills = billRepository.findByDateRange(startDate, endDate);
        BigDecimal totalSales = billRepository.getTotalSales(startDate, endDate);
        
        return new MonthlySalesReport(year, month, bills, totalSales);
    }
    
    /**
     * Generate a custom date range sales report.
     * @param startDate the start date
     * @param endDate the end date
     * @return DateRangeSalesReport object
     */
    public DateRangeSalesReport createDateRangeSalesReport(LocalDate startDate, LocalDate endDate) {
        List<Bill> bills = billRepository.findByDateRange(startDate, endDate);
        BigDecimal totalSales = billRepository.getTotalSales(startDate, endDate);
        
        return new DateRangeSalesReport(startDate, endDate, bills, totalSales);
    }
    
    // Inner classes representing different report types
    
    /**
     * Daily Sales Report structure.
     */
    public static class DailySalesReport {
        private final LocalDate date;
        private final List<Bill> bills;
        private final BigDecimal totalSales;
        private final int billCount;
        
        public DailySalesReport(LocalDate date, List<Bill> bills, BigDecimal totalSales) {
            this.date = date;
            this.bills = bills;
            this.totalSales = totalSales;
            this.billCount = bills.size();
        }
        
        public LocalDate getDate() { return date; }
        public List<Bill> getBills() { return bills; }
        public BigDecimal getTotalSales() { return totalSales; }
        public int getBillCount() { return billCount; }
        
        @Override
        public String toString() {
            return String.format("Daily Sales Report for %s:%n" +
                    "  Total Bills: %d%n" +
                    "  Total Sales: LKR %.2f",
                    date, billCount, totalSales);
        }
    }
    
    /**
     * Monthly Sales Report structure.
     */
    public static class MonthlySalesReport {
        private final int year;
        private final int month;
        private final List<Bill> bills;
        private final BigDecimal totalSales;
        private final int billCount;
        
        public MonthlySalesReport(int year, int month, List<Bill> bills, BigDecimal totalSales) {
            this.year = year;
            this.month = month;
            this.bills = bills;
            this.totalSales = totalSales;
            this.billCount = bills.size();
        }
        
        public int getYear() { return year; }
        public int getMonth() { return month; }
        public List<Bill> getBills() { return bills; }
        public BigDecimal getTotalSales() { return totalSales; }
        public int getBillCount() { return billCount; }
        
        @Override
        public String toString() {
            return String.format("Monthly Sales Report for %d-%02d:%n" +
                    "  Total Bills: %d%n" +
                    "  Total Sales: LKR %.2f",
                    year, month, billCount, totalSales);
        }
    }
    
    /**
     * Date Range Sales Report structure.
     */
    public static class DateRangeSalesReport {
        private final LocalDate startDate;
        private final LocalDate endDate;
        private final List<Bill> bills;
        private final BigDecimal totalSales;
        private final int billCount;
        
        public DateRangeSalesReport(LocalDate startDate, LocalDate endDate, 
                                   List<Bill> bills, BigDecimal totalSales) {
            this.startDate = startDate;
            this.endDate = endDate;
            this.bills = bills;
            this.totalSales = totalSales;
            this.billCount = bills.size();
        }
        
        public LocalDate getStartDate() { return startDate; }
        public LocalDate getEndDate() { return endDate; }
        public List<Bill> getBills() { return bills; }
        public BigDecimal getTotalSales() { return totalSales; }
        public int getBillCount() { return billCount; }
        
        @Override
        public String toString() {
            return String.format("Sales Report from %s to %s:%n" +
                    "  Total Bills: %d%n" +
                    "  Total Sales: LKR %.2f",
                    startDate, endDate, billCount, totalSales);
        }
    }
}
