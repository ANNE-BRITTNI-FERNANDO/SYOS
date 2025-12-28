package com.syos.repository.mysql;

import com.syos.exception.DatabaseException;
import com.syos.model.Payment;
import com.syos.model.enums.PaymentMethod;
import com.syos.repository.PaymentRepository;
import com.syos.util.ApplicationLogger;
import com.syos.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MySQL implementation of PaymentRepository.
 * Implements DAO pattern with JDBC operations.
 */
public class MySQLPaymentRepository implements PaymentRepository {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    private final DatabaseConnection dbConnection;
    
    public MySQLPaymentRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Optional<Payment> findById(Integer paymentId) {
        String sql = "SELECT * FROM payment WHERE payment_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, paymentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToPayment(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding payment by ID: {}", paymentId, e);
            throw new DatabaseException("Failed to find payment by ID: " + paymentId, e);
        }
    }
    
    @Override
    public Optional<Payment> findByBillSerialNo(Integer billSerialNo) {
        String sql = "SELECT * FROM payment WHERE bill_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, billSerialNo);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToPayment(rs));
            }
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding payment by bill serial number: {}", billSerialNo, e);
            throw new DatabaseException("Failed to find payment by bill serial number: " + billSerialNo, e);
        }
    }
    
    @Override
    public Optional<Payment> findByBillId(Integer billId) {
        return findByBillSerialNo(billId);
    }
    
    @Override
    public List<Payment> findByPaymentMethod(PaymentMethod paymentMethod) {
        String sql = "SELECT * FROM payment WHERE payment_method = ? ORDER BY payment_date DESC";
        List<Payment> payments = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, paymentMethod.name());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
            return payments;
            
        } catch (SQLException e) {
            logger.error("Error finding payments by payment method: {}", paymentMethod, e);
            throw new DatabaseException("Failed to find payments by payment method: " + paymentMethod, e);
        }
    }
    
    @Override
    public List<Payment> findByDateRange(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT * FROM payment WHERE DATE(payment_date) BETWEEN ? AND ? " +
                     "ORDER BY payment_date DESC";
        List<Payment> payments = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
            return payments;
            
        } catch (SQLException e) {
            logger.error("Error finding payments by date range: {} to {}", startDate, endDate, e);
            throw new DatabaseException("Failed to find payments by date range", e);
        }
    }
    
    @Override
    public List<Payment> findByDate(LocalDate date) {
        String sql = "SELECT * FROM payment WHERE DATE(payment_date) = ? " +
                     "ORDER BY payment_date DESC";
        List<Payment> payments = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
            return payments;
            
        } catch (SQLException e) {
            logger.error("Error finding payments by date: {}", date, e);
            throw new DatabaseException("Failed to find payments by date: " + date, e);
        }
    }
    
    @Override
    public List<Payment> findAll() {
        String sql = "SELECT * FROM payment ORDER BY payment_timestamp DESC";
        List<Payment> payments = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
            return payments;
            
        } catch (SQLException e) {
            logger.error("Error finding all payments", e);
            throw new DatabaseException("Failed to retrieve all payments", e);
        }
    }
    
    @Override
    public Payment save(Payment payment) {
        String sql = "INSERT INTO payment (bill_id, payment_method, amount_paid, " +
                     "change_amount, payment_date) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, payment.getBillSerialNo());
            stmt.setString(2, payment.getPaymentMethod().name());
            stmt.setBigDecimal(3, payment.getAmountTendered());
            stmt.setBigDecimal(4, payment.getChangeAmount());
            stmt.setTimestamp(5, Timestamp.valueOf(payment.getPaymentTimestamp()));
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Creating payment failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    payment.setPaymentId(generatedKeys.getInt(1));
                    logger.info("Payment created successfully with ID: {}", payment.getPaymentId());
                    return payment;
                } else {
                    throw new DatabaseException("Creating payment failed, no ID obtained.");
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error saving payment for bill: {}", payment.getBillSerialNo(), e);
            throw new DatabaseException("Failed to save payment", e);
        }
    }
    
    @Override
    public Payment create(Payment payment) {
        return save(payment);
    }
    
    @Override
    public Payment update(Payment payment) {
        String sql = "UPDATE payment SET bill_id = ?, payment_method = ?, " +
                     "amount_paid = ?, change_amount = ?, payment_date = ? " +
                     "WHERE payment_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, payment.getBillSerialNo());
            stmt.setString(2, payment.getPaymentMethod().name());
            stmt.setBigDecimal(3, payment.getAmountTendered());
            stmt.setBigDecimal(4, payment.getChangeAmount());
            stmt.setTimestamp(5, Timestamp.valueOf(payment.getPaymentTimestamp()));
            stmt.setInt(6, payment.getPaymentId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new DatabaseException("Updating payment failed, no rows affected.");
            }
            
            logger.info("Payment updated successfully: {}", payment.getPaymentId());
            return payment;
            
        } catch (SQLException e) {
            logger.error("Error updating payment: {}", payment.getPaymentId(), e);
            throw new DatabaseException("Failed to update payment: " + payment.getPaymentId(), e);
        }
    }
    
    @Override
    public boolean delete(Integer paymentId) {
        String sql = "DELETE FROM payment WHERE payment_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, paymentId);
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("Payment deleted successfully: {}", paymentId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Error deleting payment: {}", paymentId, e);
            throw new DatabaseException("Failed to delete payment: " + paymentId, e);
        }
    }
    
    @Override
    public BigDecimal getTotalPayments(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT COALESCE(SUM(amount_tendered - change_amount), 0) as total_payments " +
                     "FROM payment WHERE DATE(payment_timestamp) BETWEEN ? AND ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getBigDecimal("total_payments");
            }
            return BigDecimal.ZERO;
            
        } catch (SQLException e) {
            logger.error("Error getting total payments for date range: {} to {}", startDate, endDate, e);
            throw new DatabaseException("Failed to get total payments", e);
        }
    }
    
    @Override
    public BigDecimal getTotalByMethod(PaymentMethod paymentMethod, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT COALESCE(SUM(amount_tendered - change_amount), 0) as total_payments " +
                     "FROM payment WHERE payment_method = ? AND DATE(payment_timestamp) BETWEEN ? AND ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, paymentMethod.name());
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getBigDecimal("total_payments");
            }
            return BigDecimal.ZERO;
            
        } catch (SQLException e) {
            logger.error("Error getting total payments by method: {}", paymentMethod, e);
            throw new DatabaseException("Failed to get total payments by method: " + paymentMethod, e);
        }
    }
    
    @Override
    public BigDecimal getTotalByDateRange(LocalDate startDate, LocalDate endDate) {
        return getTotalPayments(startDate, endDate);
    }
    
    @Override
    public BigDecimal getTotalByPaymentMethod(PaymentMethod paymentMethod, LocalDate startDate, LocalDate endDate) {
        return getTotalByMethod(paymentMethod, startDate, endDate);
    }
    
    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setBillSerialNo(rs.getInt("bill_id"));
        payment.setPaymentMethod(PaymentMethod.valueOf(rs.getString("payment_method")));
        payment.setAmountTendered(rs.getBigDecimal("amount_paid"));
        payment.setChangeAmount(rs.getBigDecimal("change_amount"));
        payment.setPaymentTimestamp(rs.getTimestamp("payment_date").toLocalDateTime());
        return payment;
    }
}
