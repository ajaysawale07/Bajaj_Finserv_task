package com.example.webhooksqlrunner.service;

import com.example.webhooksqlrunner.config.AppProperties;
import com.example.webhooksqlrunner.model.GenerateWebhookRequest;
import com.example.webhooksqlrunner.model.GenerateWebhookResponse;
import com.example.webhooksqlrunner.model.SubmitFinalQueryRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Service
public class WebhookService {
	private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

	private final RestTemplate restTemplate;
	private final AppProperties appProperties;

	public WebhookService(RestTemplate restTemplate, AppProperties appProperties) {
		this.restTemplate = restTemplate;
		this.appProperties = appProperties;
	}

	public GenerateWebhookResponse generateWebhook() {
		String url = appProperties.getGenerateWebhookUrl();
		GenerateWebhookRequest body = new GenerateWebhookRequest(
			appProperties.getName(),
			appProperties.getRegNo(),
			appProperties.getEmail()
		);
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		HttpEntity<GenerateWebhookRequest> request = new HttpEntity<>(body, headers);
		try {
			ResponseEntity<GenerateWebhookResponse> response = restTemplate.exchange(
				url,
				HttpMethod.POST,
				request,
				GenerateWebhookResponse.class
			);
			return response.getBody();
		} catch (HttpStatusCodeException e) {
			log.error("Failed to generate webhook: status={} body={}", e.getStatusCode(), e.getResponseBodyAsString(StandardCharsets.UTF_8));
			throw e;
		}
	}

	public void submitFinalQuery(String webhookUrl, String accessToken, String finalQuery) {
		String url = StringUtils.hasText(webhookUrl) ? webhookUrl : appProperties.getDefaultSubmitUrl();
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		if (StringUtils.hasText(accessToken)) {
			headers.set(HttpHeaders.AUTHORIZATION, accessToken);
		}
		HttpEntity<SubmitFinalQueryRequest> request = new HttpEntity<>(new SubmitFinalQueryRequest(finalQuery), headers);
		try {
			ResponseEntity<String> response = restTemplate.exchange(
				url,
				HttpMethod.POST,
				request,
				String.class
			);
			log.info("Submitted finalQuery successfully. status={} body={}", response.getStatusCode(), response.getBody());
		} catch (HttpStatusCodeException e) {
			log.error("Failed to submit finalQuery: status={} body={}", e.getStatusCode(), e.getResponseBodyAsString(StandardCharsets.UTF_8));
			throw e;
		}
	}

	public boolean isRegNoOdd() {
		String regNo = Objects.toString(appProperties.getRegNo(), "");
		int lastTwo = extractLastTwoDigits(regNo);
		return lastTwo % 2 == 1;
	}

	private int extractLastTwoDigits(String regNo) {
		String digits = regNo.replaceAll("\\D+", "");
		if (digits.isEmpty()) return 0;
		if (digits.length() == 1) return Integer.parseInt(digits);
		return Integer.parseInt(digits.substring(digits.length() - 2));
	}
}


