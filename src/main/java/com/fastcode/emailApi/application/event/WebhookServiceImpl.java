package com.fastcode.emailApi.application.event;

import com.fastcode.emailApi.application.dto.WebhookEvent;
import com.fastcode.emailApi.domain.model.WebhookConfiguration;
import com.fastcode.emailApi.domain.model.WebhookDelivery;
import com.fastcode.emailApi.domain.irepository.WebhookConfigurationRepository;
import com.fastcode.emailApi.domain.irepository.WebhookDeliveryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
public class WebhookServiceImpl implements WebhookService {
    
    private static final Logger logger = LoggerFactory.getLogger(WebhookServiceImpl.class);
    private static final String HMAC_SHA256 = "HmacSHA256";
    
    @Autowired
    private WebhookConfigurationRepository webhookConfigRepository;
    
    @Autowired
    private WebhookDeliveryRepository webhookDeliveryRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Override
    public WebhookConfiguration createWebhook(WebhookConfiguration webhookConfig) {
        return webhookConfigRepository.save(webhookConfig);
    }
    
    @Override
    public WebhookConfiguration updateWebhook(Long webhookId, WebhookConfiguration webhookConfig) {
        Optional<WebhookConfiguration> existing = webhookConfigRepository.findById(webhookId);
        if (existing.isPresent()) {
            WebhookConfiguration existingConfig = existing.get();
            existingConfig.setName(webhookConfig.getName());
            existingConfig.setUrl(webhookConfig.getUrl());
            existingConfig.setSecret(webhookConfig.getSecret());
            existingConfig.setEventTypes(webhookConfig.getEventTypes());
            existingConfig.setIsActive(webhookConfig.getIsActive());
            existingConfig.setRetryCount(webhookConfig.getRetryCount());
            existingConfig.setTimeoutSeconds(webhookConfig.getTimeoutSeconds());
            return webhookConfigRepository.save(existingConfig);
        }
        throw new RuntimeException("Webhook configuration not found with ID: " + webhookId);
    }
    
    @Override
    public void deleteWebhook(Long webhookId) {
        webhookConfigRepository.deleteById(webhookId);
    }
    
    @Override
    public List<WebhookConfiguration> getAllWebhooks() {
        return webhookConfigRepository.findAll();
    }
    
    @Override
    public Optional<WebhookConfiguration> getWebhookById(Long webhookId) {
        return webhookConfigRepository.findById(webhookId);
    }
    
    @Override
    @Async
    public void triggerWebhooks(WebhookEvent event) {
        List<WebhookConfiguration> activeWebhooks = webhookConfigRepository.findByIsActiveTrue();
        
        for (WebhookConfiguration webhook : activeWebhooks) {
            if (webhook.getEventTypes().contains(event.getEventType().getValue())) {
                CompletableFuture.runAsync(() -> deliverWebhook(webhook, event));
            }
        }
    }
    
    private void deliverWebhook(WebhookConfiguration webhook, WebhookEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            String signature = generateWebhookSignature(payload, webhook.getSecret());
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("X-Webhook-Signature", signature);
            headers.set("X-Webhook-Event", event.getEventType().getValue());
            headers.set("User-Agent", "EmailAPI-Webhook/1.0");
            
            HttpEntity<String> entity = new HttpEntity<>(payload, headers);
            
            // Create webhook delivery record
            WebhookDelivery delivery = WebhookDelivery.builder()
                    .webhookId(webhook.getId())
                    .eventId(event.getEventId())
                    .url(webhook.getUrl())
                    .payload(payload)
                    .status(WebhookDelivery.DeliveryStatus.PENDING)
                    .attemptCount(0)
                    .maxAttempts(webhook.getRetryCount())
                    .build();
            
            delivery = webhookDeliveryRepository.save(delivery);
            
            // Attempt delivery
            ResponseEntity<String> response = restTemplate.exchange(
                    webhook.getUrl(),
                    HttpMethod.POST,
                    entity,
                    String.class
            );
            
            if (response.getStatusCode().is2xxSuccessful()) {
                delivery.setStatus(WebhookDelivery.DeliveryStatus.DELIVERED);
                delivery.setResponseCode(response.getStatusCode().value());
                delivery.setResponseBody(response.getBody());
                delivery.setDeliveredAt(LocalDateTime.now());
                
                // Update webhook success count
                webhook.setSuccessCount(webhook.getSuccessCount() + 1);
                webhook.setLastTriggeredAt(LocalDateTime.now());
                webhookConfigRepository.save(webhook);
                
                logger.info("Webhook delivered successfully to {} for event {}", webhook.getUrl(), event.getEventType());
            } else {
                handleWebhookFailure(delivery, response.getStatusCode().value(), response.getBody());
            }
            
        } catch (Exception e) {
            logger.error("Failed to deliver webhook to {}: {}", webhook.getUrl(), e.getMessage());
            handleWebhookFailure(webhook, event, e.getMessage());
        }
    }
    
    private void handleWebhookFailure(WebhookDelivery delivery, int responseCode, String responseBody) {
        delivery.setStatus(WebhookDelivery.DeliveryStatus.FAILED);
        delivery.setResponseCode(responseCode);
        delivery.setResponseBody(responseBody);
        delivery.setAttemptCount(delivery.getAttemptCount() + 1);
        
        if (delivery.getAttemptCount() < delivery.getMaxAttempts()) {
            delivery.setStatus(WebhookDelivery.DeliveryStatus.RETRYING);
            delivery.setNextRetryAt(LocalDateTime.now().plusMinutes(5 * delivery.getAttemptCount()));
        }
        
        webhookDeliveryRepository.save(delivery);
    }
    
    private void handleWebhookFailure(WebhookConfiguration webhook, WebhookEvent event, String errorMessage) {
        // Update webhook failure count
        webhook.setFailureCount(webhook.getFailureCount() + 1);
        webhookConfigRepository.save(webhook);
        
        logger.error("Webhook delivery failed for {}: {}", webhook.getUrl(), errorMessage);
    }
    
    @Override
    @Scheduled(fixedDelay = 60000) // Run every minute
    public void processWebhookRetries() {
        List<WebhookDelivery> retryDeliveries = webhookDeliveryRepository.findByStatusAndNextRetryAtBefore(
                WebhookDelivery.DeliveryStatus.RETRYING, 
                LocalDateTime.now()
        );
        
        for (WebhookDelivery delivery : retryDeliveries) {
            Optional<WebhookConfiguration> webhookOpt = webhookConfigRepository.findById(delivery.getWebhookId());
            if (webhookOpt.isPresent()) {
                try {
                    WebhookEvent event = objectMapper.readValue(delivery.getPayload(), WebhookEvent.class);
                    deliverWebhook(webhookOpt.get(), event);
                } catch (Exception e) {
                    logger.error("Failed to retry webhook delivery {}: {}", delivery.getId(), e.getMessage());
                }
            }
        }
    }
    
    @Override
    public List<WebhookDelivery> getWebhookDeliveries(Long webhookId) {
        return webhookDeliveryRepository.findByWebhookId(webhookId);
    }
    
    @Override
    public boolean verifyWebhookSignature(String payload, String signature, String secret) {
        String expectedSignature = generateWebhookSignature(payload, secret);
        return expectedSignature.equals(signature);
    }
    
    @Override
    public String generateWebhookSignature(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            mac.init(secretKeySpec);
            byte[] signature = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return "sha256=" + Base64.getEncoder().encodeToString(signature);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to generate webhook signature", e);
        }
    }
}
