package com.example.storemanagementbackend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class FinanceDashboardController {

    @GetMapping("/fixed-expenses")
    public ResponseEntity<List<Map<String, Object>>> getFixedExpenses() {
        List<Map<String, Object>> fixedExpenses = new ArrayList<>();
        
        // Sample fixed expenses data
        Map<String, Object> rent = new HashMap<>();
        rent.put("id", 1);
        rent.put("description", "Office Rent");
        rent.put("amount", 35000);
        rent.put("category", "Fixed");
        fixedExpenses.add(rent);
        
        Map<String, Object> salaries = new HashMap<>();
        salaries.put("id", 2);
        salaries.put("description", "Employee Salaries");
        salaries.put("amount", 120000);
        salaries.put("category", "Fixed");
        fixedExpenses.add(salaries);
        
        Map<String, Object> insurance = new HashMap<>();
        insurance.put("id", 3);
        insurance.put("description", "Insurance Premium");
        insurance.put("amount", 15000);
        insurance.put("category", "Fixed");
        fixedExpenses.add(insurance);
        
        return new ResponseEntity<>(fixedExpenses, HttpStatus.OK);
    }

    @GetMapping("/variable-expenses")
    public ResponseEntity<List<Map<String, Object>>> getVariableExpenses() {
        List<Map<String, Object>> variableExpenses = new ArrayList<>();
        
        // Sample variable expenses data
        Map<String, Object> electricity = new HashMap<>();
        electricity.put("id", 1);
        electricity.put("description", "Electric Bill");
        electricity.put("amount", 8500);
        electricity.put("category", "Variable");
        variableExpenses.add(electricity);
        
        Map<String, Object> marketing = new HashMap<>();
        marketing.put("id", 2);
        marketing.put("description", "Marketing Campaign");
        marketing.put("amount", 15000);
        marketing.put("category", "Variable");
        variableExpenses.add(marketing);
        
        Map<String, Object> supplies = new HashMap<>();
        supplies.put("id", 3);
        supplies.put("description", "Office Supplies");
        supplies.put("amount", 5000);
        supplies.put("category", "Variable");
        variableExpenses.add(supplies);
        
        return new ResponseEntity<>(variableExpenses, HttpStatus.OK);
    }

    @GetMapping("/investments")
    public ResponseEntity<List<Map<String, Object>>> getInvestments() {
        List<Map<String, Object>> investments = new ArrayList<>();
        
        // Sample investments data
        Map<String, Object> techStocks = new HashMap<>();
        techStocks.put("id", 1);
        techStocks.put("description", "Tech Stocks");
        techStocks.put("amount", 50000);
        techStocks.put("type", "Equity");
        techStocks.put("returnRate", 15.2);
        investments.add(techStocks);
        
        Map<String, Object> bonds = new HashMap<>();
        bonds.put("id", 2);
        bonds.put("description", "Government Bonds");
        bonds.put("amount", 30000);
        bonds.put("type", "Fixed Income");
        bonds.put("returnRate", 7.5);
        investments.add(bonds);
        
        Map<String, Object> mutualFunds = new HashMap<>();
        mutualFunds.put("id", 3);
        mutualFunds.put("description", "Mutual Funds");
        mutualFunds.put("amount", 25000);
        mutualFunds.put("type", "Mixed");
        mutualFunds.put("returnRate", 12.8);
        investments.add(mutualFunds);
        
        return new ResponseEntity<>(investments, HttpStatus.OK);
    }
}
