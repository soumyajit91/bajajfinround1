package com.example.hiringchallenge;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@SpringBootApplication
public class HiringchallengeApplication {

    @Value("${user.name}")
    private String name;

    @Value("${user.regNo}")
    private String regNo;

    @Value("${user.email}")
    private String email;

    public static void main(String[] args) {
        SpringApplication.run(HiringchallengeApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }

    @Bean
    public CommandLineRunner run(RestTemplate restTemplate) throws Exception {
        return args -> {
            System.out.println("✅ Application Started! Let's begin the challenge...");

            System.out.println("➡️ Step 1: Generating webhook...");
            String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
            
            Map<String, String> requestBody = Map.of(
                "name", name,
                "regNo", regNo,
                "email", email
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

            Map<String, String> webhookResponse = restTemplate.postForObject(generateWebhookUrl, requestEntity, Map.class);

            String webhookUrl = webhookResponse.get("webhook");
            String accessToken = webhookResponse.get("accessToken");

            System.out.println("...Webhook URL received: " + webhookUrl);
            System.out.println("...Access Token received: " + accessToken);

            System.out.println("➡️ Step 2: Solving the SQL problem...");
            
            String userRegNo = requestBody.get("regNo");
            String finalQuery;

            int lastTwoDigits = Integer.parseInt(userRegNo.substring(userRegNo.length() - 2));

            if (lastTwoDigits % 2 != 0) {
                System.out.println("...Registration number ends in ODD digits. Using Query 1.");
                // This is the correct solution for Question 1.
                finalQuery = "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID WHERE EXTRACT(DAY FROM p.PAYMENT_TIME) <> 1 ORDER BY p.AMOUNT DESC LIMIT 1;";
            } else {
                System.out.println("...Registration number ends in EVEN digits. Using Query 2.");
                // This part will not be used for your registration number.
                finalQuery = "This is a placeholder for the EVEN question.";
            }
            System.out.println("...Final SQL Query: " + finalQuery);

            System.out.println("➡️ Step 3: Submitting the solution...");
            
            String submissionUrl = webhookUrl; 

            Map<String, String> submissionBody = Map.of("finalQuery", finalQuery);

            HttpHeaders submissionHeaders = new HttpHeaders();
            submissionHeaders.setContentType(MediaType.APPLICATION_JSON);
            submissionHeaders.setBearerAuth(accessToken);

            HttpEntity<Map<String, String>> submissionEntity = new HttpEntity<>(submissionBody, submissionHeaders);

            String submissionResponse = restTemplate.postForObject(submissionUrl, submissionEntity, String.class);
            
            System.out.println("...Submission successful! Server response: " + submissionResponse);
            System.out.println("✅ Challenge Complete!");
        };
    }
}
