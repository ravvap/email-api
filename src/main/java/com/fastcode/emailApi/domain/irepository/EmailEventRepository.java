package com.fastcode.emailApi.domain.irepository;

import com.fastcode.emailApi.domain.model.EmailEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailEventRepository extends JpaRepository<EmailEvent, Long> {
    
    List<EmailEvent> findByEmailTrackingId(Long emailTrackingId);
    
    List<EmailEvent> findByEventType(String eventType);
}
