# Email API Accelerator — Product Usage Guide

This guide helps you install, configure, and use the Email API Accelerator to send emails via multiple providers (SMTP, Amazon SES, SendGrid, Mailgun), with support for tracking, scheduling, bulk sends, attachments, and async processing.

Contents

- [Introduction](#introduction)
- [Quick Start](#quick-start)
- [Getting Started](#getting-started)
- [Installation and Setup](#installation-and-setup)
- [Database and Liquibase](#database-and-liquibase)
- [Configuration (properties)](#configuration-properties)
- [Verify your setup](#verify-your-setup)
- [Using the Accelerator](#using-the-accelerator)
- [Useful endpoints](#useful-endpoints)

# Introduction

Overview of the Software


The Email API Accelerator is a Spring Boot module that provides robust, provider-agnostic email capabilities: multi-provider sending (SMTP, Amazon SES, SendGrid, Mailgun), open/click tracking, scheduling (Quartz), bulk parallel/sequential sends with rate limiting, retry logic, attachment and inline image support, and async processing. It exposes simple REST endpoints and a service API for seamless integration in enterprise apps.

Purpose of the Guide

This guide helps application developers integrate the Email API Accelerator into their Spring Boot applications and start sending and tracking emails quickly.

# Quick Start

1. Add the Email API module (as a dependency or via a multi-module setup). See “Installation and Setup”.
2. Configure provider and email properties (see “Configuration”).
3. Ensure database and Liquibase/Quartz are set up (see “Database and Liquibase”).
4. Start your app and call `/api/email/sendMessage` to send a test email.
5. Verify tracking via `/api/email/track/open/{emailId}` and `/api/email/track/click`.


# Getting Started

System Requirements

To set up the environment, you need:

- Hardware: CPU i5 (or equivalent), 8GB+ RAM, SSD recommended
- OS: Windows, macOS, or Linux with Java and Maven
- Software: Java 8+, Maven 3.6+, PostgreSQL 12+, Spring Boot 2.2.5+
- Optional: Eclipse (EE) or IntelliJ IDEA

# Installation and Setup

This section explains multiple ways to include and configure the Email API module in your application.

## Method 1: Directly Using a JAR File

### 1) Add the JAR File

- Build the Email API module (if you don’t already have the jar):

```bash
mvn clean package install -Dmaven.test.skip=true
```

After successful compilation, locate `email-api-0.0.1.jar` in the module’s output and copy it to your main application root folder.

### 2) Add plugin in your app `pom.xml` and install

Add the following plugin configuration to install the JAR into the local Maven repository:

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-install-plugin</artifactId>
  <version>2.5.2</version>
  <executions>
    <execution>
      <id>install-email-api-jar</id>
      <phase>validate</phase>
      <goals>
        <goal>install-file</goal>
      </goals>
      <configuration>
        <file>${project.basedir}/email-api-0.0.1.jar</file>
        <groupId>com.smartcode</groupId>
        <artifactId>email-api</artifactId>
        <version>0.0.1</version>
        <packaging>jar</packaging>
      </configuration>
    </execution>
  </executions>
</plugin>
```

Run in your app directory:

```bash
mvn clean install
```

### 3) Add dependency in your app `pom.xml`

```xml
<dependency>
  <groupId>com.smartcode</groupId>
  <artifactId>email-api</artifactId>
  <version>0.0.1</version>
</dependency>
```

## Method 2: Using a Multi-Module Project

### 1) Create project structure

- Create a root folder (e.g., `accelerator`) and place modules inside it: `email-api/` and your app (e.g., `demo/`).
- Create your app using a Spring Boot version compatible with the module (e.g., `2.2.5.RELEASE`).

### 2) Create parent `pom.xml` in the root folder

Use your organization’s parent POM or a minimal parent with dependency management, then run `mvn clean install` at the root.

#### 3) Create accelerators/pom.xml

Inside the accelerators folder, create a `pom.xml`:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
   <modelVersion>4.0.0</modelVersion>
   <groupId>com.smartcode</groupId>
   <artifactId>accelerators</artifactId>
   <version>1.0.0</version>
   <packaging>pom</packaging>
   <modules>
       <module>email-api</module>
   </modules>
</project>
```

### 4) Add module dependency in your app `pom.xml`

```xml
<dependency>
  <groupId>com.smartcode</groupId>
  <artifactId>email-api</artifactId>
  <version>0.0.1</version>
</dependency>
```

# Database and Liquibase

### Liquibase

Include the Email API and Quartz changelogs in your Liquibase master file if you manage schemas via Liquibase. The accelerator references Quartz tables to support scheduling.

```xml
<databaseChangeLog>
  <include file="db/changelog/db.quartzTables.xml" relativeToChangelogFile="false"/>
</databaseChangeLog>
```

Alternatively, you may apply the SQL directly (for non-Liquibase setups):

- `email-api-create-table.sql` — contains the `email_tracking` table and Quartz schema definitions required by the scheduler.

### Core tables created

- `email_tracking` — tracks recipient, subject, body, sent date, open/click flags, and version.
- Quartz tables — `qrtz_job_details`, `qrtz_triggers`, `qrtz_cron_triggers`, `qrtz_simple_triggers`, `qrtz_fired_triggers`, `qrtz_scheduler_state`, `qrtz_locks`.

# Configuration (properties)

Minimal configuration (also see Quick Start):

```properties
# Provider selection
email.provider.default=SMTP
email.address.from=noreply@example.com

# SMTP
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Amazon SES
aws.accessKeyId=your-access-key
aws.secretKey=your-secret-key
aws.region=us-east-1

# SendGrid
sendgrid.api.key=your-sendgrid-api-key

# Mailgun
mailgun.api.key=your-mailgun-api-key
mailgun.api.domain=your-domain.mailgun.org
mailgun.api.baseurl=https://api.mailgun.net/v3



# Rate limit and retry
rate.limit.emails.per.second=5
max.retry.attempts=3
retry.attempts.interval=1000

# Async thread pool
email.threadpool.core-pool-size=10
email.threadpool.max-pool-size=50
email.threadpool.queue-capacity=500
email.threadpool.keep-alive-seconds=60
email.threadpool.thread-name-prefix=emailTaskExecutor-
```


# Verify your setup

1) Start your application with the configured properties and database.

2) Send a basic email using SMTP (JSON body example):

```bash
curl --location 'http://localhost:8080/api/email/sendMessage' \
  --header 'Content-Type: application/json' \
  --data '{
    "to": "recipient@example.com",
    "subject": "Test Email",
    "content": "Hello from Email API",
    "isHtml": false
  }'
```

3) For attachments/inline images, use multipart form-data with `EmailMessageAttachmentInput` on the same endpoint.

4) Track opens by embedding an image pointing to `/api/email/track/open/{emailId}` and verify that `is_open` updates in `email_tracking`.

5) Track clicks by wrapping links with `/api/email/track/click?emailId={emailId}&url={encodedUrl}` and verify that `is_click` updates.

# Using the Accelerator

The module exposes REST endpoints to send emails and track events, and internally uses strategies to select providers at runtime.

- Single email: `POST /api/email/sendMessage` — JSON or multipart to support attachments/inline images.
- Bulk sequential: `POST /api/email/sendBulkMessage` — JSON array of messages; rate limiting applied.
- Bulk parallel: `POST /api/email/sendBulkMessageWithParallel` — JSON array; processed concurrently using the configured thread pool.
- Open tracking: `GET /api/email/track/open/{emailId}` — returns a transparent 1x1 pixel.
- Click tracking: `GET /api/email/track/click?emailId={id}&url={encodedUrl}` — logs click and redirects to the original URL.

Scheduling

- Provide `scheduledTime` in the `EmailMessage` to schedule sends via Quartz; the module creates jobs and triggers accordingly.

DTO examples

```json
{
  "to": "recipient@example.com",
  "cc": "cc@example.com",
  "bcc": "",
  "from": "sender@example.com",
  "replyTo": "reply@example.com",
  "subject": "Welcome",
  "content": "<h1>Hello</h1>",
  "isHtml": true,
  "scheduledTime": "2024-01-01T12:00:00",
  "defaultEmailProvider": "SMTP"
}
```

# Useful endpoints

- Email: `POST /api/email/sendMessage`, `POST /api/email/sendBulkMessage`, `POST /api/email/sendBulkMessageWithParallel`
- Tracking: `GET /api/email/track/open/{emailId}`, `GET /api/email/track/click?emailId={id}&url={encodedUrl}`
- Swagger UI (if enabled): `/swagger-ui.html`
- Actuator (if enabled): `/actuator/*`



