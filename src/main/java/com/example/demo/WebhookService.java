package com.example.demo;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookService {

    public void execute() {
        RestTemplate restTemplate = new RestTemplate();
        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "Abhilasha Sarode");
        requestBody.put("regNo", "ADT23SOCB0023");
        requestBody.put("email", "sarodeabhilasha057@gmail.com");

        HttpHeaders genHeaders = new HttpHeaders();
        genHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> genEntity = new HttpEntity<>(requestBody, genHeaders);

        ResponseEntity<Map> response = restTemplate.postForEntity(generateUrl, genEntity, Map.class);

        String webhookUrl = (String) response.getBody().get("webhook");
        String accessToken = (String) response.getBody().get("accessToken");

        System.out.println("Webhook: " + webhookUrl);
        System.out.println("Token: " + accessToken);

        String sqlQuery = "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID WHERE DAY(p.PAYMENT_TIME) != 1 ORDER BY p.AMOUNT DESC LIMIT 1";

        // Step 3: Submit answer
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> answerBody = new HashMap<>();
        answerBody.put("finalQuery", sqlQuery);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(answerBody, headers);

        ResponseEntity<String> finalResponse = restTemplate.postForEntity(webhookUrl, entity, String.class);

        System.out.println("Final Response: " + finalResponse.getBody());
    }
}