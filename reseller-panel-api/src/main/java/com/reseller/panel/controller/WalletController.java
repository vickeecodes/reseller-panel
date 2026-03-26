package com.reseller.panel.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.reseller.panel.dto.BalanceResponse;
import com.reseller.panel.dto.CreditResponse;
import com.reseller.panel.dto.DebitResponse;
import com.reseller.panel.dto.WalletCreditRequest;
import com.reseller.panel.dto.WalletDebitRequest;
import com.reseller.panel.dto.WalletDetailsResponse;
import com.reseller.panel.response.ApiResponse;
import com.reseller.panel.service.WalletService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class WalletController {

	private final WalletService walletService;	
	
	@PostMapping("/api/admin/wallet/credit")
	public ResponseEntity<ApiResponse<CreditResponse>> credit(
	        @Valid @RequestBody WalletCreditRequest request) {

	    CreditResponse response = walletService.credit(
	            request.getWalletId(),
	            request.getAmount()
	    );

	    return ResponseEntity.ok(
	            ApiResponse.success(response, "Amount credited successfully")
	    );
	}
	
	// debit wallet
	@PostMapping("/api/admin/wallet/debit")
	public ResponseEntity<ApiResponse<DebitResponse>> debit(
	        @Valid @RequestBody WalletDebitRequest request) {

	    DebitResponse response = walletService.debit(
	            request.getWalletId(),
	            request.getAmount()
	    );

	    return ResponseEntity.ok(
	            ApiResponse.success(response, "Amount debited successfully")
	    );
	}	
	@GetMapping("/api/reseller/{userId}/details")
	public ResponseEntity<ApiResponse<WalletDetailsResponse>> getWalletDetails(
	        @PathVariable Long userId) {

	    WalletDetailsResponse data = walletService.getWalletDetailsByUserId(userId);

	    return ResponseEntity.ok(
	            ApiResponse.success(data, "Wallet details fetched successfully")
	    );
	}
	@GetMapping("/api/reseller/wallet/{userId}/checkBal")
	public ResponseEntity<ApiResponse<BalanceResponse>> checkBalance(
	        @PathVariable Long userId) {

	    BalanceResponse data = walletService.getBalanceByUserId(userId);

	    return ResponseEntity.ok(
	            ApiResponse.success(data, "Balance fetched successfully")
	    );
	}
}
