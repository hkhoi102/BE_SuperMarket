package com.smartretail.orderservice.service;

import com.smartretail.orderservice.client.CustomerServiceClient;
import com.smartretail.orderservice.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CustomerInfoService {

    @Autowired
    private CustomerServiceClient customerServiceClient;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    public Long getCustomerIdFromToken(String authHeader) {
        String token = jwtTokenProvider.extractTokenFromHeader(authHeader);
        if (token == null || !jwtTokenProvider.validateToken(token)) {
            throw new RuntimeException("Invalid or expired token");
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        if (userId == null) {
            throw new RuntimeException("User ID not found in token");
        }

        try {
            Map<String, Object> response = customerServiceClient.getCustomerByUserId(userId, authHeader);
            if (response != null) {
                // Customer Service trả về CustomerInfo object trực tiếp, không wrap trong "data"
                Long customerId = ((Number) response.get("id")).longValue();
                return customerId;
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to get customer information: " + e.getMessage());
        }

        throw new RuntimeException("Customer not found for user ID: " + userId);
    }

    public Map<String, Object> getCustomerInfoFromToken(String authHeader) {
        String token = jwtTokenProvider.extractTokenFromHeader(authHeader);
        if (token == null || !jwtTokenProvider.validateToken(token)) {
            throw new RuntimeException("Invalid or expired token");
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        if (userId == null) {
            throw new RuntimeException("User ID not found in token");
        }

        try {
            Map<String, Object> response = customerServiceClient.getCustomerByUserId(userId, authHeader);
            if (response != null) {
                // Customer Service trả về CustomerInfo object trực tiếp
                return response;
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to get customer information: " + e.getMessage());
        }

        throw new RuntimeException("Customer not found for user ID: " + userId);
    }
}
