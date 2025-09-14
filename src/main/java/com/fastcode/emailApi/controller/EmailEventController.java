package com.fastcode.emailApi.controller;

import com.fastcode.emailApi.application.dto.EmailEventPayload;
import com.fastcode.emailApi.application.dto.WebhookEvent;
import com.fastcode.emailApi.domain.model.WebhookConfiguration;
import com.fastcode.emailApi.domain.model.WebhookDelivery;
import com.fastcode.emailApi.application.event.EmailEventService;
import com.fastcode.emailApi.application.event.WebhookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/webhooks")
public class EmailEventController {

    @Autowired 
    private EmailEventService emailEventService;
    
    @Autowired
    private WebhookService webhookService;

    @PostMapping("/email/open")
    public ResponseEntity<Void> handleEmailOpen(@RequestBody EmailEventPayload payload) {
        emailEventService.processEmailOpen(payload);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/email/click")
    public ResponseEntity<Void> handleEmailClick(
            @RequestBody EmailEventPayload payload,
            @RequestParam(required = false) String url) {
        if (url != null) {
            payload.setUrl(url);
        }
        emailEventService.processEmailClick(payload);
        return ResponseEntity.ok().build();
    }
    
    // Webhook Management Endpoints
    
    @PostMapping("/configurations")
    public ResponseEntity<WebhookConfiguration> createWebhook(@Valid @RequestBody WebhookConfiguration webhookConfig) {
        WebhookConfiguration created = webhookService.createWebhook(webhookConfig);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/configurations/{webhookId}")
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
    
    @DeleteMapping("/configurations/{webhookId}")
    public ResponseEntity<Void> deleteWebhook(@PathVariable Long webhookId) {
        webhookService.deleteWebhook(webhookId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/configurations")
    public ResponseEntity<List<WebhookConfiguration>> getAllWebhooks() {
        List<WebhookConfiguration> webhooks = webhookService.getAllWebhooks();
        return ResponseEntity.ok(webhooks);
    }
    
    @GetMapping("/configurations/{webhookId}")
    public ResponseEntity<WebhookConfiguration> getWebhookById(@PathVariable Long webhookId) {
        Optional<WebhookConfiguration> webhook = webhookService.getWebhookById(webhookId);
        return webhook.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/configurations/{webhookId}/deliveries")
    public ResponseEntity<List<WebhookDelivery>> getWebhookDeliveries(@PathVariable Long webhookId) {
        List<WebhookDelivery> deliveries = webhookService.getWebhookDeliveries(webhookId);
        return ResponseEntity.ok(deliveries);
    }
    
    // Third-party webhook endpoints (for receiving webhooks from email providers)
    
    @PostMapping("/providers/sendgrid")
    public ResponseEntity<Void> handleSendGridWebhook(@RequestBody String payload, 
                                                     @RequestHeader("X-Twilio-Email-Event-Webhook-Signature") String signature) {
        // Process SendGrid webhook
        processProviderWebhook("sendgrid", payload, signature);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/providers/mailgun")
    public ResponseEntity<Void> handleMailgunWebhook(@RequestBody String payload,
                                                    @RequestHeader("X-Mailgun-Signature") String signature) {
        // Process Mailgun webhook
        processProviderWebhook("mailgun", payload, signature);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/providers/ses")
    public ResponseEntity<Void> handleSESWebhook(@RequestBody String payload,
                                                @RequestHeader("X-Amz-Sns-Message-Type") String messageType) {
        // Process AWS SES SNS webhook
        processProviderWebhook("ses", payload, null);
        return ResponseEntity.ok().build();
    }
    
    private void processProviderWebhook(String provider, String payload, String signature) {
        // Parse provider-specific webhook payload and convert to WebhookEvent
        // This would be implemented based on each provider's webhook format
        // For now, we'll create a generic event
        WebhookEvent event = WebhookEvent.builder()
                .eventId(java.util.UUID.randomUUID().toString())
                .eventType(WebhookEvent.EventType.PROCESSED)
                .provider(provider)
                .timestamp(java.time.LocalDateTime.now())
                .build();
        
        webhookService.triggerWebhooks(event);
    }
}
