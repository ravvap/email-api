package com.fastcode.emailApi.domain.irepository;

import com.fastcode.emailApi.domain.model.WebhookDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WebhookDeliveryRepository extends JpaRepository<WebhookDelivery, Long> {
    
    List<WebhookDelivery> findByWebhookId(Long webhookId);
    
    List<WebhookDelivery> findByStatusAndNextRetryAtBefore(WebhookDelivery.DeliveryStatus status, LocalDateTime nextRetryAt);
    
    List<WebhookDelivery> findByEventId(String eventId);
}
