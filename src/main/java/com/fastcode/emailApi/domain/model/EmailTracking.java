package com.fastcode.emailApi.domain.model;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "email_tracking")
@Getter @Setter
public class EmailTracking {

 	@Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

	@Basic
    @Column(name = "to_", nullable = false, length = 256)    
    private String to;

    @Basic
    @Column(name = "subject", nullable = true, length = 256)
    private String subject;

    @Basic
    @Column(columnDefinition = "TEXT",name = "body", nullable = true)
    private String body;

    @Basic
    @Column(name = "sent_date", nullable = true)
    private LocalDateTime sentDate;

   	@Basic
    @Column(name = "is_click", nullable = true)
    private Boolean isClick;

   	@Basic
    @Column(name = "is_open", nullable = true)
    private Boolean isOpen;
    
    @Basic
    @Column(name = "message_id", length = 500)
    private String messageId;
    
    @Basic
    @Column(name = "provider", length = 100)
    private String provider;
    
    @Basic
    @Column(name = "status", length = 50)
    private String status;
    
    @Basic
    @Column(name = "delivery_status", length = 50)
    private String deliveryStatus;
    
    @Basic
    @Column(name = "bounce_reason", length = 500)
    private String bounceReason;
    
    @Basic
    @Column(name = "open_count")
    private Integer openCount;
    
    @Basic
    @Column(name = "click_count")
    private Integer clickCount;
    
    @Basic
    @Column(name = "first_opened_at")
    private LocalDateTime firstOpenedAt;
    
    @Basic
    @Column(name = "last_opened_at")
    private LocalDateTime lastOpenedAt;
    
    @Basic
    @Column(name = "first_clicked_at")
    private LocalDateTime firstClickedAt;
    
    @Basic
    @Column(name = "last_clicked_at")
    private LocalDateTime lastClickedAt;
    
    @Basic
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
    
    @Basic
    @Column(name = "bounced_at")
    private LocalDateTime bouncedAt;
    
    @Basic
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Basic
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "emailTracking", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<EmailEvent> events;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (openCount == null) openCount = 0;
        if (clickCount == null) clickCount = 0;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

