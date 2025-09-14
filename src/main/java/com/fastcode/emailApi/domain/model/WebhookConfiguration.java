package com.fastcode.emailApi.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "webhook_configurations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookConfiguration {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "url", nullable = false, length = 500)
    private String url;
    
    @Column(name = "secret", length = 255)
    private String secret;
    
    @ElementCollection
    @CollectionTable(name = "webhook_event_types", joinColumns = @JoinColumn(name = "webhook_id"))
    @Column(name = "event_type")
    private List<String> eventTypes;
    
    @Column(name = "is_active")
    private Boolean isActive;
    
    @Column(name = "retry_count")
    private Integer retryCount;
    
    @Column(name = "timeout_seconds")
    private Integer timeoutSeconds;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "last_triggered_at")
    private LocalDateTime lastTriggeredAt;
    
    @Column(name = "success_count")
    private Long successCount;
    
    @Column(name = "failure_count")
    private Long failureCount;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isActive == null) isActive = true;
        if (retryCount == null) retryCount = 3;
        if (timeoutSeconds == null) timeoutSeconds = 30;
        if (successCount == null) successCount = 0L;
        if (failureCount == null) failureCount = 0L;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
