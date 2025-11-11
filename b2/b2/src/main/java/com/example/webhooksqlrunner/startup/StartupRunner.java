package com.example.webhooksqlrunner.startup;

import com.example.webhooksqlrunner.config.AppProperties;
import com.example.webhooksqlrunner.model.GenerateWebhookResponse;
import com.example.webhooksqlrunner.service.WebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

@Component
public class StartupRunner implements ApplicationRunner {
	private static final Logger log = LoggerFactory.getLogger(StartupRunner.class);

	private final WebhookService webhookService;
	private final AppProperties appProperties;

	public StartupRunner(WebhookService webhookService, AppProperties appProperties) {
		this.webhookService = webhookService;
		this.appProperties = appProperties;
	}

	@Override
	public void run(ApplicationArguments args) throws Exception {
		log.info("Starting webhook SQL runner...");
		GenerateWebhookResponse response = webhookService.generateWebhook();
		if (response == null) {
			throw new IllegalStateException("generateWebhook returned null response");
		}
		String webhookUrl = response.getWebhook();
		String accessToken = response.getAccessToken();
		log.info("Received webhook URL and access token.");

		boolean isOdd = webhookService.isRegNoOdd();
		String sql = loadSql(isOdd ? "queries/odd.sql" : "queries/even.sql");
		if (sql == null || sql.isBlank()) {
			throw new IllegalStateException("Final SQL is empty. Please put your SQL into resources/queries/" + (isOdd ? "odd.sql" : "even.sql"));
		}
		webhookService.submitFinalQuery(webhookUrl, accessToken, sql);
	}

	private String loadSql(String path) throws IOException {
		ClassPathResource resource = new ClassPathResource(path);
		if (!resource.exists()) {
			log.error("SQL file not found on classpath: {}", path);
			return null;
		}
		try (var in = resource.getInputStream()) {
			byte[] bytes = in.readAllBytes();
			return new String(bytes, StandardCharsets.UTF_8).trim();
		}
	}
}


