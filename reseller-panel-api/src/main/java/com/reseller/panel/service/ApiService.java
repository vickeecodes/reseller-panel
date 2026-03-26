package com.reseller.panel.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.reseller.panel.dto.ApiRequest;
import com.reseller.panel.entity.ApiLog;
import com.reseller.panel.entity.enums.Status;
import com.reseller.panel.repository.ApiLogRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ApiService {

    private final RestTemplate restTemplate;
    private final WalletService walletService;
    private final ApiLogRepository apiLogRepo;

    @Value("${api.token}")
    private String TOKEN;

    @Value("${api.base.url}")
    private String BASE_URL;

    public Object processApi(Long walletId, ApiRequest apiRequest) {

        Double charge = 10.0;
        Double totalAmount = charge + apiRequest.getAmount();

        String url = BASE_URL + "/posts";

        // 🔥 STEP 1: HANDLE INSUFFICIENT BALANCE
        try {
            walletService.debit(walletId, totalAmount);
        } catch (Exception ex) {

            walletService.saveFailedTransaction(walletId, totalAmount, "INSUFFICIENT_BALANCE");

            apiLogRepo.save(ApiLog.builder()
                    .apiName("recharge")
                    .request("INSUFFICIENT BALANCE")
                    .response(ex.getMessage())
                    .status(Status.FAILED)
                    .build());

            throw ex;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = new HashMap<>();
            body.put("mobileNumber", apiRequest.getMobileNumber());
            body.put("operator", apiRequest.getOperator());
            body.put("amount", apiRequest.getAmount());

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(body, headers);

            ResponseEntity<Object> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    Object.class
            );

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new RuntimeException("Recharge Failed from API");
            }

            Object responseBody = response.getBody();

            apiLogRepo.save(ApiLog.builder()
                    .apiName("recharge")
                    .request(body.toString())
                    .response(responseBody.toString())
                    .status(Status.SUCCESS)
                    .build());

            return responseBody;

        } catch (Exception ex) {

            // 🔥 API FAIL CASE
            walletService.saveFailedTransaction(walletId, totalAmount, "API_FAILED");

            apiLogRepo.save(ApiLog.builder()
                    .apiName("recharge")
                    .request("FAILED REQUEST")
                    .response(ex.getMessage())
                    .status(Status.FAILED)
                    .build());

            // 🔥 REFUND
            walletService.credit(walletId, totalAmount);

            throw new RuntimeException("Recharge Failed: " + ex.getMessage());
        }
    }
}