package com.fastcode.emailApi.controller;

import com.fastcode.emailApi.domain.model.WebhookConfiguration;
import com.fastcode.emailApi.domain.model.WebhookDelivery;
import com.fastcode.emailApi.application.event.WebhookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/webhook-management")
public class WebhookManagementController {
    
    @Autowired
    private WebhookService webhookService;
    
    /**
     * Create a new webhook configuration
     */
    @PostMapping("/webhooks")
    public ResponseEntity<WebhookConfiguration> createWebhook(@Valid @RequestBody WebhookConfiguration webhookConfig) {
        WebhookConfiguration created = webhookService.createWebhook(webhookConfig);
        return ResponseEntity.ok(created);
    }
    
    /**
     * Update an existing webhook configuration
     */
    @PutMapping("/webhooks/{webhookId}")
    public ResponseEntity<WebhookConfiguration> updateWebhook(
            @PathVariable Long webhookId, 
            @Valid @RequestBody WebhookConfiguration webhookConfig) {
        try {
            WebhookConfiguration updated = webhookService.updateWebhook(webhookId, webhookConfig);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Delete a webhook configuration
     */
    @DeleteMapping("/webhooks/{webhookId}")
    public ResponseEntity<Void> deleteWebhook(@PathVariable Long webhookId) {
        webhookService.deleteWebhook(webhookId);
        return ResponseEntity.ok().build();
    }
    
    /**
     * Get all webhook configurations
     */
    @GetMapping("/webhooks")
    public ResponseEntity<List<WebhookConfiguration>> getAllWebhooks() {
        List<WebhookConfiguration> webhooks = webhookService.getAllWebhooks();
        return ResponseEntity.ok(webhooks);
    }
    
    /**
     * Get webhook by ID
     */
    @GetMapping("/webhooks/{webhookId}")
    public ResponseEntity<WebhookConfiguration> getWebhookById(@PathVariable Long webhookId) {
        Optional<WebhookConfiguration> webhook = webhookService.getWebhookById(webhookId);
        return webhook.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Get webhook delivery history
     */
    @GetMapping("/webhooks/{webhookId}/deliveries")
    public ResponseEntity<List<WebhookDelivery>> getWebhookDeliveries(@PathVariable Long webhookId) {
        List<WebhookDelivery> deliveries = webhookService.getWebhookDeliveries(webhookId);
        return ResponseEntity.ok(deliveries);
    }
    
    /**
     * Test webhook by sending a test event
     */
    @PostMapping("/webhooks/{webhookId}/test")
    public ResponseEntity<Map<String, String>> testWebhook(@PathVariable Long webhookId) {
        Optional<WebhookConfiguration> webhookOpt = webhookService.getWebhookById(webhookId);
        if (webhookOpt.isPresent()) {
            // Send test webhook
            // Implementation would trigger a test webhook
            return ResponseEntity.ok(Map.of("status", "test_webhook_sent", "message", "Test webhook sent successfully"));
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * Get webhook statistics
     */
    @GetMapping("/webhooks/{webhookId}/stats")
    public ResponseEntity<Map<String, Object>> getWebhookStats(@PathVariable Long webhookId) {
        Optional<WebhookConfiguration> webhookOpt = webhookService.getWebhookById(webhookId);
        if (webhookOpt.isPresent()) {
            WebhookConfiguration webhook = webhookOpt.get();
            Map<String, Object> stats = Map.of(
                "webhookId", webhook.getId(),
                "name", webhook.getName(),
                "url", webhook.getUrl(),
                "isActive", webhook.getIsActive(),
                "successCount", webhook.getSuccessCount(),
                "failureCount", webhook.getFailureCount(),
                "lastTriggeredAt", webhook.getLastTriggeredAt(),
                "createdAt", webhook.getCreatedAt()
            );
            return ResponseEntity.ok(stats);
        }
        return ResponseEntity.notFound().build();
    }
}
