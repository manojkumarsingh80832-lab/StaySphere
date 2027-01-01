package com.staysphere.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer")
public class CustomerTestController {

    @GetMapping("/test")
    public ResponseEntity<String> testCustomerAuth() {
        return ResponseEntity.ok("Welcome! Customer authentication successful.");
    }
}