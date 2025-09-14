package com.fastcode.emailApi.application.event;

import com.fastcode.emailApi.application.dto.WebhookEvent;
import com.fastcode.emailApi.domain.model.WebhookConfiguration;
import com.fastcode.emailApi.domain.model.WebhookDelivery;

import java.util.List;
import java.util.Optional;

public interface WebhookService {
    
    /**
     * Register a new webhook configuration
     */
    WebhookConfiguration createWebhook(WebhookConfiguration webhookConfig);
    
    /**
     * Update an existing webhook configuration
     */
    WebhookConfiguration updateWebhook(Long webhookId, WebhookConfiguration webhookConfig);
    
    /**
     * Delete a webhook configuration
     */
    void deleteWebhook(Long webhookId);
    
    /**
     * Get all webhook configurations
     */
    List<WebhookConfiguration> getAllWebhooks();
    
    /**
     * Get webhook by ID
     */
    Optional<WebhookConfiguration> getWebhookById(Long webhookId);
    
    /**
     * Trigger webhooks for a specific event
     */
    void triggerWebhooks(WebhookEvent event);
    
    /**
     * Process webhook delivery retries
     */
    void processWebhookRetries();
    
    /**
     * Get webhook delivery status
     */
    List<WebhookDelivery> getWebhookDeliveries(Long webhookId);
    
    /**
     * Verify webhook signature
     */
    boolean verifyWebhookSignature(String payload, String signature, String secret);
    
    /**
     * Generate webhook signature
     */
    String generateWebhookSignature(String payload, String secret);
}
