package com.reseller.panel.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.reseller.panel.dto.ApiRequest;
import com.reseller.panel.response.ApiResponse;
import com.reseller.panel.service.ApiService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reseller")
@RequiredArgsConstructor
public class ApiController {

    private final ApiService apiService;

    @PostMapping("/recharge")
    public ResponseEntity<ApiResponse<Object>> callApi(
            @RequestParam Long walletId,
            @RequestBody ApiRequest request) {

    	Object response = apiService.processApi(walletId, request);
    	return ResponseEntity.ok(ApiResponse.success(response));
    }
}