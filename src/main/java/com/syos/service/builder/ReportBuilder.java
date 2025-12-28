package com.syos.service.builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Builder for constructing Report configurations.
 * Implements Builder Pattern for flexible report creation.
 * Provides fluent API for configuring report parameters.
 */
public class ReportBuilder {
    
    private String reportTitle;
    private LocalDate startDate;
    private LocalDate endDate;
    private String generatedBy;
    private Map<String, Object> parameters;
    private boolean includeSummary;
    private boolean includeDetails;
    private boolean includeCharts;
    
    /**
     * Create a new ReportBuilder with defaults.
     */
    public ReportBuilder() {
        this.parameters = new HashMap<>();
        this.includeSummary = true;
        this.includeDetails = true;
        this.includeCharts = false;
    }
    
    public ReportBuilder title(String title) {
        this.reportTitle = title;
        return this;
    }
    
    public ReportBuilder startDate(LocalDate startDate) {
        this.startDate = startDate;
        return this;
    }
    
    public ReportBuilder endDate(LocalDate endDate) {
        this.endDate = endDate;
        return this;
    }
    
    public ReportBuilder generatedBy(String generatedBy) {
        this.generatedBy = generatedBy;
        return this;
    }
    
    public ReportBuilder parameter(String key, Object value) {
        this.parameters.put(key, value);
        return this;
    }
    
    public ReportBuilder includeSummary(boolean include) {
        this.includeSummary = include;
        return this;
    }
    
    public ReportBuilder includeDetails(boolean include) {
        this.includeDetails = include;
        return this;
    }
    
    public ReportBuilder includeCharts(boolean include) {
        this.includeCharts = include;
        return this;
    }
    
    /**
     * Add minimum sale filter.
     * @param minimumSale minimum sale amount to include
     * @return this builder
     */
    public ReportBuilder minimumSale(BigDecimal minimumSale) {
        this.parameters.put("minimumSale", minimumSale);
        return this;
    }
    
    /**
     * Add maximum sale filter.
     * @param maximumSale maximum sale amount to include
     * @return this builder
     */
    public ReportBuilder maximumSale(BigDecimal maximumSale) {
        this.parameters.put("maximumSale", maximumSale);
        return this;
    }
    
    /**
     * Filter by bill type.
     * @param billType the bill type to filter by
     * @return this builder
     */
    public ReportBuilder billType(String billType) {
        this.parameters.put("billType", billType);
        return this;
    }
    
    /**
     * Filter by user ID.
     * @param userId the user ID to filter by
     * @return this builder
     */
    public ReportBuilder userId(Integer userId) {
        this.parameters.put("userId", userId);
        return this;
    }
    
    /**
     * Build the report configuration.
     * @return map containing all report parameters
     */
    public Map<String, Object> build() {
        Map<String, Object> config = new HashMap<>();
        config.put("reportTitle", reportTitle);
        config.put("startDate", startDate);
        config.put("endDate", endDate);
        config.put("generatedBy", generatedBy);
        config.put("parameters", new HashMap<>(parameters));
        config.put("includeSummary", includeSummary);
        config.put("includeDetails", includeDetails);
        config.put("includeCharts", includeCharts);
        return config;
    }
    
    // Getters for individual properties (if needed by report generators)
    
    public String getReportTitle() {
        return reportTitle;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public String getGeneratedBy() {
        return generatedBy;
    }
    
    public Map<String, Object> getParameters() {
        return new HashMap<>(parameters);
    }
    
    public boolean isIncludeSummary() {
        return includeSummary;
    }
    
    public boolean isIncludeDetails() {
        return includeDetails;
    }
    
    public boolean isIncludeCharts() {
        return includeCharts;
    }
}
