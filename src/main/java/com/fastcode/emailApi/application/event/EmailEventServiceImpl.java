package com.fastcode.emailApi.application.event;

import com.fastcode.emailApi.application.dto.EmailEventPayload;
import com.fastcode.emailApi.application.dto.WebhookEvent;
import com.fastcode.emailApi.domain.irepository.EmailEventRepository;
import com.fastcode.emailApi.domain.irepository.EmailTrackingRepository;
import com.fastcode.emailApi.domain.model.EmailEvent;
import com.fastcode.emailApi.domain.model.EmailTracking;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class EmailEventServiceImpl implements EmailEventService {
    
    @Autowired
    private EmailTrackingRepository emailTrackingRepository;
    
    @Autowired
    private EmailEventRepository emailEventRepository;
    
    @Autowired
    private WebhookService webhookService;
    
    @Override
    public void processEmailOpen(EmailEventPayload eventPayload) {
        try {
            Long emailId = Long.valueOf(eventPayload.getTrackingId());
            Optional<EmailTracking> emailOpt = emailTrackingRepository.findById(emailId);
            
            if (emailOpt.isPresent()) {
                EmailTracking email = emailOpt.get();
                
                // Update email tracking
                email.setIsOpen(true);
                email.setOpenCount(email.getOpenCount() + 1);
                
                if (email.getFirstOpenedAt() == null) {
                    email.setFirstOpenedAt(LocalDateTime.now());
                }
                email.setLastOpenedAt(LocalDateTime.now());
                
                emailTrackingRepository.save(email);
                
                // Create email event
                EmailEvent event = EmailEvent.builder()
                        .emailTracking(email)
                        .eventType("open")
                        .eventData(eventPayload.toString())
                        .createdAt(LocalDateTime.now())
                        .build();
                
                emailEventRepository.save(event);
                
                // Trigger webhook
                WebhookEvent webhookEvent = WebhookEvent.builder()
                        .eventId(UUID.randomUUID().toString())
                        .eventType(WebhookEvent.EventType.OPENED)
                        .emailId(emailId.toString())
                        .recipient(email.getTo())
                        .timestamp(LocalDateTime.now())
                        .provider(email.getProvider())
                        .status("opened")
                        .build();
                
                webhookService.triggerWebhooks(webhookEvent);
            }
        } catch (Exception e) {
            // Log error but don't throw to avoid breaking the tracking pixel
            System.err.println("Error processing email open: " + e.getMessage());
        }
    }
    
    @Override
    public void processEmailClick(EmailEventPayload eventPayload) {
        try {
            Long emailId = Long.valueOf(eventPayload.getTrackingId());
            Optional<EmailTracking> emailOpt = emailTrackingRepository.findById(emailId);
            
            if (emailOpt.isPresent()) {
                EmailTracking email = emailOpt.get();
                
                // Update email tracking
                email.setIsClick(true);
                email.setClickCount(email.getClickCount() + 1);
                
                if (email.getFirstClickedAt() == null) {
                    email.setFirstClickedAt(LocalDateTime.now());
                }
                email.setLastClickedAt(LocalDateTime.now());
                
                emailTrackingRepository.save(email);
                
                // Create email event
                EmailEvent event = EmailEvent.builder()
                        .emailTracking(email)
                        .eventType("click")
                        .eventData(eventPayload.toString())
                        .createdAt(LocalDateTime.now())
                        .build();
                
                emailEventRepository.save(event);
                
                // Trigger webhook
                WebhookEvent webhookEvent = WebhookEvent.builder()
                        .eventId(UUID.randomUUID().toString())
                        .eventType(WebhookEvent.EventType.CLICKED)
                        .emailId(emailId.toString())
                        .recipient(email.getTo())
                        .timestamp(LocalDateTime.now())
                        .provider(email.getProvider())
                        .status("clicked")
                        .url(eventPayload.getUrl())
                        .build();
                
                webhookService.triggerWebhooks(webhookEvent);
            }
        } catch (Exception e) {
            // Log error but don't throw to avoid breaking the click tracking
            System.err.println("Error processing email click: " + e.getMessage());
        }
    }
}
