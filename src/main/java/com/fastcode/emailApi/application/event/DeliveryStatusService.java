package com.fastcode.emailApi.application.event;

import com.fastcode.emailApi.application.dto.WebhookEvent;
import com.fastcode.emailApi.domain.irepository.EmailTrackingRepository;
import com.fastcode.emailApi.domain.model.EmailTracking;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class DeliveryStatusService {
    
    @Autowired
    private EmailTrackingRepository emailTrackingRepository;
    
    @Autowired
    private WebhookService webhookService;
    
    /**
     * Update email delivery status based on provider webhook
     */
    public void updateDeliveryStatus(String messageId, String status, String reason) {
        Optional<EmailTracking> emailOpt = emailTrackingRepository.findByMessageId(messageId);
        
        if (emailOpt.isPresent()) {
            EmailTracking email = emailOpt.get();
            email.setDeliveryStatus(status);
            email.setUpdatedAt(LocalDateTime.now());
            
            switch (status.toLowerCase()) {
                case "delivered":
                    email.setDeliveredAt(LocalDateTime.now());
                    break;
                case "bounced":
                case "dropped":
                    email.setBouncedAt(LocalDateTime.now());
                    email.setBounceReason(reason);
                    break;
            }
            
            emailTrackingRepository.save(email);
            
            // Trigger webhook for delivery status update
            WebhookEvent webhookEvent = WebhookEvent.builder()
                    .eventId(java.util.UUID.randomUUID().toString())
                    .eventType(WebhookEvent.EventType.valueOf(status.toUpperCase()))
                    .emailId(email.getId().toString())
                    .messageId(messageId)
                    .recipient(email.getTo())
                    .timestamp(LocalDateTime.now())
                    .provider(email.getProvider())
                    .status(status)
                    .reason(reason)
                    .build();
            
            webhookService.triggerWebhooks(webhookEvent);
        }
    }
    
    /**
     * Process bounce event
     */
    public void processBounce(String messageId, String bounceType, String bounceReason) {
        updateDeliveryStatus(messageId, "bounced", bounceReason);
    }
    
    /**
     * Process delivery event
     */
    public void processDelivery(String messageId) {
        updateDeliveryStatus(messageId, "delivered", null);
    }
    
    /**
     * Process spam report event
     */
    public void processSpamReport(String messageId, String reason) {
        updateDeliveryStatus(messageId, "spam_report", reason);
    }
    
    /**
     * Process unsubscribe event
     */
    public void processUnsubscribe(String messageId) {
        updateDeliveryStatus(messageId, "unsubscribed", null);
    }
}
