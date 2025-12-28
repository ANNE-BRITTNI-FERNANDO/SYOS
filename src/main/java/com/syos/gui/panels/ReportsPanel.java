package com.syos.gui.panels;

import com.syos.client.ServerConnection;
import com.syos.network.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Reports Panel for admin.
 * Generate and view various system reports.
 */
public class ReportsPanel extends JPanel {
    
    private static final Logger logger = LoggerFactory.getLogger("SYOS_APPLICATION");
    
    private ServerConnection serverConnection;
    private String username;
    
    private JComboBox<String> reportTypeComboBox;
    private JSpinner fromDateSpinner, toDateSpinner;
    private JTable reportTable;
    private DefaultTableModel reportTableModel;
    private JTextArea summaryArea;
    
    public ReportsPanel(ServerConnection serverConnection, String username) {
        this.serverConnection = serverConnection;
        this.username = username;
        
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Top panel - report selection
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.add(new JLabel("Report Type:"));
        
        String[] reportTypes = {
                "Daily Sales Report",
                "Product Sales Report",
                "Stock Level Report",
                "Low Stock Items",
                "Customer Purchase History",
                "Employee Performance",
                "Payment Methods Summary"
        };
        reportTypeComboBox = new JComboBox<>(reportTypes);
        topPanel.add(reportTypeComboBox);
        
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(new JLabel("From Date:"));
        
        SpinnerDateModel fromModel = new SpinnerDateModel();
        fromDateSpinner = new JSpinner(fromModel);
        JSpinner.DateEditor fromEditor = new JSpinner.DateEditor(fromDateSpinner, "yyyy-MM-dd");
        fromDateSpinner.setEditor(fromEditor);
        fromDateSpinner.setPreferredSize(new Dimension(120, 25));
        topPanel.add(fromDateSpinner);
        
        topPanel.add(new JLabel("To Date:"));
        
        SpinnerDateModel toModel = new SpinnerDateModel();
        toDateSpinner = new JSpinner(toModel);
        JSpinner.DateEditor toEditor = new JSpinner.DateEditor(toDateSpinner, "yyyy-MM-dd");
        toDateSpinner.setEditor(toEditor);
        toDateSpinner.setPreferredSize(new Dimension(120, 25));
        topPanel.add(toDateSpinner);
        
        JButton generateButton = new JButton("Generate Report");
        generateButton.setBackground(new Color(76, 175, 80));
        generateButton.setForeground(Color.WHITE);
        generateButton.addActionListener(e -> generateReport());
        topPanel.add(generateButton);
        
        JButton exportButton = new JButton("Export to CSV");
        exportButton.addActionListener(e -> exportReport());
        topPanel.add(exportButton);
        
        // Center - report table
        reportTableModel = new DefaultTableModel();
        reportTable = new JTable(reportTableModel);
        JScrollPane tableScroll = new JScrollPane(reportTable);
        
        // Bottom - summary panel
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Report Summary"));
        bottomPanel.setPreferredSize(new Dimension(0, 150));
        
        summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane summaryScroll = new JScrollPane(summaryArea);
        bottomPanel.add(summaryScroll, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void generateReport() {
        String reportType = (String) reportTypeComboBox.getSelectedItem();
        
        Request request = new Request(RequestType.REPORTS, "generate");
        request.addParameter("reportType", mapReportType(reportType));
        request.addParameter("fromDate", fromDateSpinner.getValue().toString());
        request.addParameter("toDate", toDateSpinner.getValue().toString());
        
        Response response = serverConnection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            displayReport(response);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to generate report: " + response.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private String mapReportType(String displayName) {
        switch (displayName) {
            case "Daily Sales Report": return "DAILY_SALES";
            case "Product Sales Report": return "PRODUCT_SALES";
            case "Stock Level Report": return "STOCK_LEVELS";
            case "Low Stock Items": return "LOW_STOCK";
            case "Customer Purchase History": return "CUSTOMER_HISTORY";
            case "Employee Performance": return "EMPLOYEE_PERFORMANCE";
            case "Payment Methods Summary": return "PAYMENT_METHODS";
            default: return "DAILY_SALES";
        }
    }
    
    private void displayReport(Response response) {
        // Clear existing data
        reportTableModel.setRowCount(0);
        reportTableModel.setColumnCount(0);
        
        // Get columns
        @SuppressWarnings("unchecked")
        List<String> columns = (List<String>) response.getData("columns");
        if (columns != null) {
            for (String col : columns) {
                reportTableModel.addColumn(col);
            }
        }
        
        // Get data
        @SuppressWarnings("unchecked")
        List<List<Object>> rows = (List<List<Object>>) response.getData("rows");
        if (rows != null) {
            for (List<Object> row : rows) {
                reportTableModel.addRow(row.toArray());
            }
        }
        
        // Display summary
        String summary = (String) response.getData("summary");
        if (summary != null) {
            summaryArea.setText(summary);
        } else {
            summaryArea.setText("Total Records: " + reportTableModel.getRowCount());
        }
    }
    
    private void exportReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Report");
        fileChooser.setSelectedFile(new java.io.File("report_" + System.currentTimeMillis() + ".csv"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            JOptionPane.showMessageDialog(this, "Export functionality will be implemented here",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
