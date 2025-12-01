package com.example.webhooksql;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Component
public class StartupRunner implements CommandLineRunner {

  private final WebhookService webhookService;

  public StartupRunner(WebhookService webhookService) {
    this.webhookService = webhookService;
  }

  @Override
  public void run(String... args) {
    System.out.println("=== StartupRunner: Calling webhook generator ===");

    Map<String, Object> response;
    try {
      response = webhookService.generateWebhook();
    } catch (Exception ex) {
      System.err.println("Error while calling webhook generator: " + ex.getMessage());
      ex.printStackTrace();
      return;
    }

    if (response == null) {
      System.err.println("Generator returned null. Check connectivity or endpoint.");
      return;
    }

    System.out.println("Full generator response:");
    System.out.println(response);

    Optional<String> webhook = webhookService.extractCallbackUrl(response);
    Optional<String> token = webhookService.extractAccessToken(response);

    System.out.println("Detected callback/webhook URL: " + webhook.orElse("<not found>"));
    System.out.println("Detected accessToken: " + (token.isPresent() ? "<found>" : "<not found>"));

    // Print nested "data" if present (helpful for inspection)
    Object data = response.get("data");
    if (data != null) {
      System.out.println("'data' field content:");
      System.out.println(data);
    }

    System.out.println("=== StartupRunner finished ===");
  }
}
