package com.example.webhooksqlrunner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
	private String name;
	private String regNo;
	private String email;

	private String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
	private String defaultSubmitUrl = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getRegNo() {
		return regNo;
	}

	public void setRegNo(String regNo) {
		this.regNo = regNo;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getGenerateWebhookUrl() {
		return generateWebhookUrl;
	}

	public void setGenerateWebhookUrl(String generateWebhookUrl) {
		this.generateWebhookUrl = generateWebhookUrl;
	}

	public String getDefaultSubmitUrl() {
		return defaultSubmitUrl;
	}

	public void setDefaultSubmitUrl(String defaultSubmitUrl) {
		this.defaultSubmitUrl = defaultSubmitUrl;
	}
}


