package com.syos.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.syos.model.Bill;

/**
 * Utility class for managing bill file operations.
 * 
 * <p>This class handles saving bills as text files with formatted content.
 * Bills are saved in a configurable directory with sequential numbering.</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Handles only bill file I/O</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class BillFileManager {
    private static final Logger logger = LoggerFactory.getLogger(BillFileManager.class);
    private static final DateTimeFormatter DATE_FORMAT = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private final String billStoragePath;
    
    /**
     * Constructs a BillFileManager with the configured storage path.
     */
    public BillFileManager() {
        this.billStoragePath = ConfigurationManager.getInstance()
            .getProperty("app.bill.storage.path", "bills/");
        ensureDirectoryExists();
    }
    
    /**
     * Constructs a BillFileManager with a custom storage path.
     * 
     * @param billStoragePath the directory path for storing bills
     */
    public BillFileManager(String billStoragePath) {
        this.billStoragePath = billStoragePath;
        ensureDirectoryExists();
    }
    
    /**
     * Ensures the bill storage directory exists, creating it if necessary.
     */
    private void ensureDirectoryExists() {
        try {
            Path path = Paths.get(billStoragePath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                logger.info("Created bill storage directory: {}", billStoragePath);
            }
        } catch (IOException e) {
            logger.error("Failed to create bill storage directory", e);
            throw new RuntimeException("Cannot create bill storage directory", e);
        }
    }
    
    /**
     * Saves a bill to a text file.
     * 
     * @param bill the bill to save
     * @return the path to the saved file
     * @throws IOException if file operations fail
     */
    public String saveBillToFile(Bill bill) throws IOException {
        String fileName = generateFileName(bill);
        String fullPath = billStoragePath + fileName;
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fullPath))) {
            writer.write(formatBillContent(bill));
            logger.info("Bill saved to file: {}", fullPath);
            return fullPath;
        } catch (IOException e) {
            logger.error("Failed to save bill to file: {}", fullPath, e);
            throw e;
        }
    }
    
    /**
     * Generates a file name for the bill.
     * 
     * @param bill the bill
     * @return the generated file name
     */
    private String generateFileName(Bill bill) {
        return String.format("BILL_%05d_%s.txt", 
            bill.getSerialNo(),
            bill.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")));
    }
    
    /**
     * Formats the bill content for file output.
     * 
     * @param bill the bill to format
     * @return formatted bill content
     */
    private String formatBillContent(Bill bill) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("=".repeat(60)).append("\n");
        sb.append("            SYOS GROCERY MANAGEMENT SYSTEM\n");
        sb.append("=".repeat(60)).append("\n\n");
        
        sb.append(String.format("Bill No: %d\n", bill.getSerialNo()));
        sb.append(String.format("Date: %s\n", bill.getBillDate().format(DATE_FORMAT)));
        sb.append(String.format("Type: %s\n", bill.getBillType()));
        
        if (bill.getProcessedBy() != null) {
            sb.append(String.format("Processed By: %s\n", bill.getProcessedBy()));
        }
        
        sb.append("-".repeat(60)).append("\n");
        sb.append(String.format("%-30s %8s %10s %10s\n", 
            "Item", "Qty", "Unit Price", "Total"));
        sb.append("-".repeat(60)).append("\n");
        
        bill.getBillItems().forEach(item -> {
            sb.append(String.format("%-30s %8d %10.2f %10.2f\n",
                "Item-" + item.getItemId(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getTotalAmount()));
        });
        
        sb.append("-".repeat(60)).append("\n");
        sb.append(String.format("%50s: %10.2f\n", "Subtotal", bill.getSubtotal()));
        sb.append(String.format("%50s: %10.2f\n", "Tax", bill.getTaxAmount()));
        sb.append(String.format("%50s: %10.2f\n", "TOTAL", bill.getTotalAmount()));
        sb.append("=".repeat(60)).append("\n");
        
        sb.append("\n          Thank you for shopping at SYOS!\n");
        sb.append("=".repeat(60)).append("\n");
        
        return sb.toString();
    }
    
    /**
     * Checks if a bill file exists.
     * 
     * @param billSerialNo the bill serial number
     * @return true if file exists, false otherwise
     */
    public boolean billFileExists(int billSerialNo) {
        File directory = new File(billStoragePath);
        if (!directory.exists() || !directory.isDirectory()) {
            return false;
        }
        
        String prefix = String.format("BILL_%05d_", billSerialNo);
        File[] files = directory.listFiles((dir, name) -> name.startsWith(prefix));
        
        return files != null && files.length > 0;
    }
}
