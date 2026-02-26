package com.smartcode.emailApi.domain.model;

import java.util.Date;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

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
    @Column(name = "sent_date", nullable = true, length = 256)
    private Date sentDate;

   	@Basic
    @Column(name = "is_click", nullable = true, length = 256)
    private Boolean isClick;

   	@Basic
    @Column(name = "is_open", nullable = true, length = 256)
    private Boolean isOpen;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTo() {
		return to;
	}

	public void setTo(String to) {
		this.to = to;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public Date getSentDate() {
		return sentDate;
	}

	public void setSentDate(Date sentDate) {
		this.sentDate = sentDate;
	}

	public Boolean getIsClick() {
		return isClick;
	}

	public void setIsClick(Boolean isClick) {
		this.isClick = isClick;
	}

	public Boolean getIsOpen() {
		return isOpen;
	}

	public void setIsOpen(Boolean isOpen) {
		this.isOpen = isOpen;
	}

   	
}

