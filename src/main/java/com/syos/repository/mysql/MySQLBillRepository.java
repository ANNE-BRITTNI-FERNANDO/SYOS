package com.syos.repository.mysql;

import com.syos.exception.DatabaseException;
import com.syos.model.Bill;
import com.syos.model.enums.BillStatus;
import com.syos.model.enums.BillType;
import com.syos.repository.BillRepository;
import com.syos.util.ApplicationLogger;
import com.syos.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MySQL implementation of BillRepository.
 * Implements DAO pattern with JDBC operations.
 */
public class MySQLBillRepository implements BillRepository {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final DatabaseConnection dbConnection;
    
    public MySQLBillRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Optional<Bill> findBySerialNo(Integer serialNo) {
        String sql = "SELECT * FROM bill WHERE serial_no = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, serialNo);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToBill(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding bill by serial number: {}", serialNo, e);
            throw new DatabaseException("Failed to find bill by serial number: " + serialNo, e);
        }
    }
    
    @Override
    public Optional<Bill> findById(Integer billId) {
        String sql = "SELECT * FROM Bill WHERE bill_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, billId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToBill(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding bill by ID: {}", billId, e);
            throw new DatabaseException("Failed to find bill by ID: " + billId, e);
        }
    }
    
    @Override
    public Bill create(Bill bill) {
        return save(bill);
    }
    
    @Override
    public List<Bill> findByCustomer(Integer customerId) {
        String sql = "SELECT * FROM bill WHERE customer_id = ? ORDER BY bill_date DESC";
        List<Bill> bills = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                bills.add(mapResultSetToBill(rs));
            }
            return bills;
            
        } catch (SQLException e) {
            logger.error("Error finding bills by customer: {}", customerId, e);
            throw new DatabaseException("Failed to find bills by customer: " + customerId, e);
        }
    }
    
    @Override
    public List<Bill> findByType(BillType billType) {
        String sql = "SELECT * FROM bill WHERE bill_type = ? ORDER BY bill_date DESC";
        List<Bill> bills = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, billType.name());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                bills.add(mapResultSetToBill(rs));
            }
            return bills;
            
        } catch (SQLException e) {
            logger.error("Error finding bills by type: {}", billType, e);
            throw new DatabaseException("Failed to find bills by type: " + billType, e);
        }
    }
    
    @Override
    public List<Bill> findByStatus(BillStatus billStatus) {
        String sql = "SELECT * FROM bill WHERE bill_status = ? ORDER BY bill_date DESC";
        List<Bill> bills = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, billStatus.name());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                bills.add(mapResultSetToBill(rs));
            }
            return bills;
            
        } catch (SQLException e) {
            logger.error("Error finding bills by status: {}", billStatus, e);
            throw new DatabaseException("Failed to find bills by status: " + billStatus, e);
        }
    }
    
    @Override
    public List<Bill> findByProcessedBy(String username) {
        String sql = "SELECT * FROM bill WHERE processed_by = ? ORDER BY bill_date DESC";
        List<Bill> bills = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                bills.add(mapResultSetToBill(rs));
            }
            return bills;
            
        } catch (SQLException e) {
            logger.error("Error finding bills processed by: {}", username, e);
            throw new DatabaseException("Failed to find bills processed by: " + username, e);
        }
    }
    
    @Override
    public List<Bill> findByDateRange(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT * FROM bill WHERE bill_date BETWEEN ? AND ? ORDER BY bill_date DESC";
        List<Bill> bills = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                bills.add(mapResultSetToBill(rs));
            }
            return bills;
            
        } catch (SQLException e) {
            logger.error("Error finding bills by date range: {} to {}", startDate, endDate, e);
            throw new DatabaseException("Failed to find bills by date range", e);
        }
    }
    
    @Override
    public List<Bill> findByDate(LocalDate date) {
        String sql = "SELECT * FROM bill WHERE bill_date = ? ORDER BY serial_no DESC";
        List<Bill> bills = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                bills.add(mapResultSetToBill(rs));
            }
            return bills;
            
        } catch (SQLException e) {
            logger.error("Error finding bills by date: {}", date, e);
            throw new DatabaseException("Failed to find bills by date: " + date, e);
        }
    }
    
    @Override
    public List<Bill> findAll() {
        String sql = "SELECT * FROM bill ORDER BY bill_date DESC, serial_no DESC";
        List<Bill> bills = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                bills.add(mapResultSetToBill(rs));
            }
            return bills;
            
        } catch (SQLException e) {
            logger.error("Error finding all bills", e);
            throw new DatabaseException("Failed to retrieve all bills", e);
        }
    }
    
    @Override
    public Bill save(Bill bill) {
        // Generate serial number if not already set
        if (bill.getSerialNo() == null || bill.getSerialNo().isEmpty()) {
            bill.setSerialNo(generateSerialNumber());
        }
        
        // Try INSERT with discount_amount first, fall back to without if column doesn't exist
        String sql = "INSERT INTO bill (serial_no, bill_date, bill_type, customer_id, issued_by_user_id, " +
                     "subtotal, discount_amount, tax_amount, total_amount, status, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, bill.getSerialNo());
            stmt.setTimestamp(2, Timestamp.valueOf(bill.getBillDate()));
            stmt.setString(3, bill.getBillType().name());
            if (bill.getCustomerId() != null) {
                stmt.setInt(4, bill.getCustomerId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            stmt.setInt(5, bill.getIssuedByUserId());
            stmt.setBigDecimal(6, bill.getSubtotal());
            stmt.setBigDecimal(7, bill.getDiscountAmount() != null ? bill.getDiscountAmount() : BigDecimal.ZERO);
            stmt.setBigDecimal(8, bill.getTaxAmount());
            stmt.setBigDecimal(9, bill.getTotalAmount());
            stmt.setString(10, bill.getBillStatus().name());
            stmt.setTimestamp(11, Timestamp.valueOf(bill.getCreatedAt()));
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Creating bill failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    bill.setBillId(generatedKeys.getInt(1));
                    logger.info("Bill created successfully with ID: {} and serial number: {}", 
                               bill.getBillId(), bill.getSerialNo());
                    return bill;
                } else {
                    throw new DatabaseException("Creating bill failed, no bill ID obtained.");
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error saving bill", e);
            throw new DatabaseException("Failed to save bill", e);
        }
    }
    
    public String generateSerialNumber() {
        // Generate serial number format: BILL-YYYYMMDD-NNNN
        LocalDateTime now = LocalDateTime.now();
        String datePart = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // Get count of bills today
        String countSql = "SELECT COUNT(*) FROM bill WHERE DATE(bill_date) = CURDATE()";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(countSql);
             ResultSet rs = stmt.executeQuery()) {
            
            int count = 0;
            if (rs.next()) {
                count = rs.getInt(1) + 1;
            }
            
            return String.format("BILL-%s-%04d", datePart, count);
            
        } catch (SQLException e) {
            logger.error("Error generating serial number", e);
            // Fallback to timestamp-based serial number
            return String.format("BILL-%s-%d", datePart, System.currentTimeMillis() % 10000);
        }
    }
    
    @Override
    public Bill update(Bill bill) {
        String sql = "UPDATE bill SET bill_date = ?, bill_type = ?, customer_id = ?, " +
                     "issued_by_user_id = ?, subtotal = ?, tax_amount = ?, total_amount = ?, " +
                     "status = ?, updated_at = ? WHERE serial_no = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(bill.getBillDate()));
            stmt.setString(2, bill.getBillType().name());
            if (bill.getCustomerId() != null) {
                stmt.setInt(3, bill.getCustomerId());
            } else {
                stmt.setNull(3, Types.INTEGER);
            }
            stmt.setInt(4, bill.getIssuedByUserId());
            stmt.setBigDecimal(5, bill.getSubtotal());
            stmt.setBigDecimal(6, bill.getTaxAmount());
            stmt.setBigDecimal(7, bill.getTotalAmount());
            stmt.setString(8, bill.getBillStatus().name());
            stmt.setTimestamp(9, Timestamp.valueOf(bill.getUpdatedAt()));
            stmt.setString(10, bill.getSerialNo());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Updating bill failed, no rows affected.");
            }
            
            logger.info("Bill updated successfully: {}", bill.getSerialNo());
            return bill;
            
        } catch (SQLException e) {
            logger.error("Error updating bill: {}", bill.getSerialNo(), e);
            throw new DatabaseException("Failed to update bill: " + bill.getSerialNo(), e);
        }
    }
    
    @Override
    public boolean delete(Integer serialNo) {
        String sql = "DELETE FROM bill WHERE serial_no = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, serialNo.toString());
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("Bill deleted successfully: {}", serialNo);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error deleting bill: {}", serialNo, e);
            throw new DatabaseException("Failed to delete bill: " + serialNo, e);
        }
    }
    
    @Override
    public BigDecimal getTotalSales(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) as total_sales FROM bill " +
                     "WHERE bill_date BETWEEN ? AND ? AND bill_status = 'PAID'";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getBigDecimal("total_sales");
            }
            return BigDecimal.ZERO;
            
        } catch (SQLException e) {
            logger.error("Error getting total sales for date range: {} to {}", startDate, endDate, e);
            throw new DatabaseException("Failed to get total sales", e);
        }
    }
    
    @Override
    public int countByStatus(BillStatus billStatus) {
        String sql = "SELECT COUNT(*) as bill_count FROM bill WHERE bill_status = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, billStatus.name());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("bill_count");
            }
            return 0;
            
        } catch (SQLException e) {
            logger.error("Error counting bills by status: {}", billStatus, e);
            throw new DatabaseException("Failed to count bills by status: " + billStatus, e);
        }
    }
    
    @Override
    public int generateNextSerialNo() {
        String sql = "SELECT COALESCE(MAX(serial_no), 0) + 1 as next_serial FROM bill";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt("next_serial");
            }
            return 1;
            
        } catch (SQLException e) {
            logger.error("Error generating next bill serial number", e);
            throw new DatabaseException("Failed to generate next bill serial number", e);
        }
    }
    
    private Bill mapResultSetToBill(ResultSet rs) throws SQLException {
        Bill bill = new Bill();
        bill.setBillId(rs.getInt("bill_id"));
        bill.setSerialNo(rs.getString("serial_no"));
        bill.setBillDate(rs.getTimestamp("bill_date").toLocalDateTime());
        bill.setBillType(BillType.valueOf(rs.getString("bill_type")));
        
        int customerId = rs.getInt("customer_id");
        if (!rs.wasNull()) {
            bill.setCustomerId(customerId);
        }
        
        bill.setIssuedByUserId(rs.getInt("issued_by_user_id"));
        bill.setSubtotal(rs.getBigDecimal("subtotal"));
        
        // Try to read discount_amount column (may not exist in older schema)
        try {
            BigDecimal discount = rs.getBigDecimal("discount_amount");
            bill.setDiscountAmount(discount != null ? discount : BigDecimal.ZERO);
        } catch (SQLException e) {
            bill.setDiscountAmount(BigDecimal.ZERO);
        }
        
        bill.setTaxAmount(rs.getBigDecimal("tax_amount"));
        bill.setTotalAmount(rs.getBigDecimal("total_amount"));
        bill.setBillStatus(BillStatus.valueOf(rs.getString("status")));
        bill.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            bill.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return bill;
    }
}
