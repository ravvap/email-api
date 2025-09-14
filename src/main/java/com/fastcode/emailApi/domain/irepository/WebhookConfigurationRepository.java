package com.fastcode.emailApi.domain.irepository;

import com.fastcode.emailApi.domain.model.WebhookConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WebhookConfigurationRepository extends JpaRepository<WebhookConfiguration, Long> {
    
    List<WebhookConfiguration> findByIsActiveTrue();
    
    List<WebhookConfiguration> findByIsActiveTrueAndEventTypesContaining(String eventType);
}
