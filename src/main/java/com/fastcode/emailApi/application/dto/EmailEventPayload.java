package com.fastcode.emailApi.application.dto;

public class EmailEventPayload {
    private String trackingId;
    private String eventType; // "open" or "click"
    private String timestamp;
    private String url; // URL for click events

    public EmailEventPayload(String trackingId, String eventType, String timestamp) {
        this.trackingId = trackingId;
        this.eventType = eventType;
        this.timestamp = timestamp;
    }

    public EmailEventPayload(String trackingId, String eventType, String timestamp, String url) {
        this.trackingId = trackingId;
        this.eventType = eventType;
        this.timestamp = timestamp;
        this.url = url;
    }

    public String getTrackingId() {
        return trackingId;
    }

    public void setTrackingId(String trackingId) {
        this.trackingId = trackingId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
