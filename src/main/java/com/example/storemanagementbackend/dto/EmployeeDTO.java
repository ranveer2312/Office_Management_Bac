package com.example.storemanagementbackend.dto;

import lombok.Data;

@Data
public class EmployeeDTO {
    private String name;
    private String id;
    private String department;
    private String designation;
    private String joiningDate;
    private String location;
    private String bank;
    private String pf;
    private String uan;
    private int workDays;
}