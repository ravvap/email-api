package com.fastcode.emailApi.application.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookEvent {
    
    @JsonProperty("event_id")
    private String eventId;
    
    @JsonProperty("event_type")
    private EventType eventType;
    
    @JsonProperty("email_id")
    private String emailId;
    
    @JsonProperty("message_id")
    private String messageId;
    
    @JsonProperty("recipient")
    private String recipient;
    
    @JsonProperty("timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime timestamp;
    
    @JsonProperty("provider")
    private String provider;
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("reason")
    private String reason;
    
    @JsonProperty("url")
    private String url;
    
    @JsonProperty("user_agent")
    private String userAgent;
    
    @JsonProperty("ip_address")
    private String ipAddress;
    
    @JsonProperty("metadata")
    private Map<String, Object> metadata;
    
    @JsonProperty("webhook_id")
    private String webhookId;
    
    public enum EventType {
        SENT("sent"),
        DELIVERED("delivered"),
        BOUNCED("bounced"),
        DROPPED("dropped"),
        OPENED("opened"),
        CLICKED("clicked"),
        UNSUBSCRIBED("unsubscribed"),
        SPAM_REPORT("spam_report"),
        DEFERRED("deferred"),
        PROCESSED("processed"),
        FAILED("failed");
        
        private final String value;
        
        EventType(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
    }
}
