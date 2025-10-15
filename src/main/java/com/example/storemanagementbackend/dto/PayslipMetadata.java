// File: com.example.storemanagementbackend.dto.PayslipMetadata.java
package com.example.storemanagementbackend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayslipMetadata {
    private int year;
    private int month;
    private String monthName;
    private double netPay;
    private String payslipUrl;
}