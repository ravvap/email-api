package com.smartcode.emailApi.application.event;


import com.smartcode.emailApi.application.dto.EmailEventPayload;

public interface EmailEventService {
    void processEmailOpen(EmailEventPayload eventPayload);
    void processEmailClick(EmailEventPayload eventPayload);
}
