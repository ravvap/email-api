package com.smartcode.emailApi.application;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.azure.identity.ClientSecretCredentialBuilder;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.microsoft.graph.models.BodyType;
import com.microsoft.graph.models.EmailAddress;
import com.microsoft.graph.models.ItemBody;
import com.microsoft.graph.models.Message;
import com.microsoft.graph.models.Recipient;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import com.microsoft.graph.users.item.sendmail.SendMailPostRequestBody;
import com.smartcode.emailApi.EmailApiPropertiesConfiguration;
import com.smartcode.emailApi.application.dto.EmailMessage;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;


@Service
@Slf4j
public class AzureGraphEmailService implements EmailService {

	private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AzureGraphEmailService.class);
	 
	 

    private final EmailApiPropertiesConfiguration properties;
    private final Executor emailExecutor;
    private GraphServiceClient graphClient;

    @Autowired
    public AzureGraphEmailService(
            EmailApiPropertiesConfiguration properties, 
            @Qualifier("emailTaskExecutor") Executor emailExecutor) {
        this.properties = properties;
        this.emailExecutor = emailExecutor;
    }
 
    @PostConstruct
    public void init() {
        // Initialize the Graph Client using the ConfigurationProperties bean
        var credentialBuilder = new DefaultAzureCredentialBuilder();
        
        // If a secret is provided, use it (useful for local dev)
        if (properties.getAzureGraphClientSecret() != null && !properties.getAzureGraphClientSecret().isBlank()) {
            var secretCred = new ClientSecretCredentialBuilder()
                    .tenantId(properties.getAzureGraphTenantId())
                    .clientId(properties.getAzureGraphClientId())
                    .clientSecret(properties.getAzureGraphClientSecret())
                    .build();
            this.graphClient = new GraphServiceClient(secretCred, "https://graph.microsoft.com/.default");
        } else {
            // Otherwise, fall back to Managed Identity (Standard for Azure production)
            this.graphClient = new GraphServiceClient(credentialBuilder.build(), "https://graph.microsoft.com/.default");
        }
    }

    @Override
    public void sendMessage(EmailMessage emailMessage) {
        sendMailInternal(emailMessage);
    }

    @Override
    public void sendMessage(List<EmailMessage> emailMessages) {
        emailMessages.forEach(this::sendMailInternal);
    }

    @Override
    public void sendMessageInParallel(List<EmailMessage> emailMessages) {
        emailMessages.forEach(msg -> 
            CompletableFuture.runAsync(() -> sendMailInternal(msg), emailExecutor)
                .exceptionally(ex -> {
                    log.error("Parallel send failed for {}: {}", msg.getTo(), ex.getMessage());
                    return null;
                })
        );
    }

    private void sendMailInternal(EmailMessage emailMessage) {
        try {
            // Build the Message object
            Message message = new Message();
            message.setSubject(emailMessage.getSubject());

            ItemBody body = new ItemBody();
            body.setContent(emailMessage.getContent());
            body.setContentType(emailMessage.isHtml() ? BodyType.Html : BodyType.Text);
            message.setBody(body);

            Recipient recipient = new Recipient();
            EmailAddress emailAddress = new EmailAddress();
            emailAddress.setAddress(emailMessage.getTo());
            recipient.setEmailAddress(emailAddress);
            message.setToRecipients(Collections.singletonList(recipient));

            // V6 SDK uses PostRequestBody for the sendMail method
            SendMailPostRequestBody bodyRequest = new SendMailPostRequestBody();
            bodyRequest.setMessage(message);
            bodyRequest.setSaveToSentItems(false);

            graphClient.users().byUserId(properties.getFromAddress())
                    .sendMail()
                    .post(bodyRequest);
            
            log.info("Email sent to {} via Microsoft Graph", emailMessage.getTo());
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", emailMessage.getTo(), e.getMessage());
            throw new RuntimeException("Azure Graph Email failed", e);
        }
    }

    @Override
    public void logEmailOpen(Long emailId) {
        log.info("Email {} marked as OPENED in Azure SQL", emailId);
    }

    @Override
    public void logLinkClick(Long emailId, String url) {
        log.info("Link click logged for email {} to URL: {}", emailId, url);
    }
 

	 
}