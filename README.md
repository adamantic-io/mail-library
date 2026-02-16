# Adamantic Mail Library

A Spring Boot library for sending transactional emails with Mailgun support and Spring Boot auto-configuration.

## Features

- Spring Boot auto-configuration
- Mailgun provider implementation
- Fake provider for testing
- Transactional emails (activation, password reset)
- Internationalization support (locale-based templates)
- Async HTTP client (Spring WebFlux WebClient)

## Installation

Add the JitPack repository and dependency to your `pom.xml`:

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.github.adamantic-io</groupId>
        <artifactId>mail-library</artifactId>
        <version>v0.1.0</version>
    </dependency>
</dependencies>
```

## Configuration

The library uses Spring Boot `@ConfigurationProperties` and reads configuration from environment variables.

### Environment Variables

| Variable              | Property                     | Description                    |
|-----------------------|------------------------------|--------------------------------|
| `MAIL_PROVIDER`       | `mail.provider`              | Provider: `mailgun` or `fake`  |
| `MAIL_MAILGUN_FROM`   | `mail.mailgun.from`          | Sender email address           |
| `MAILGUN_API_KEY`     | `mail.mailgun.api-key`       | Mailgun API key                |
| `MAILGUN_DOMAIN`      | `mail.mailgun.domain`        | Mailgun domain                 |
| `MAILGUN_BASE_URL`    | `mail.mailgun.base-url`      | Mailgun API base URL           |
| `MAILGUN_SUPPORT_URL` | `mail.mailgun.support-url`   | Support URL for email links    |
| `MAILGUN_TIMEOUT`     | `mail.mailgun.timeout`       | API timeout (e.g., `30s`)      |
| `MAIL_FAKE_FROM`      | `mail.fake.from`             | Sender for fake provider       |

### Example `.env` file

```bash
MAIL_PROVIDER=mailgun
MAIL_MAILGUN_FROM=noreply@example.com
MAILGUN_API_KEY=your-mailgun-api-key
MAILGUN_DOMAIN=mg.example.com
MAILGUN_BASE_URL=https://api.mailgun.net
MAILGUN_SUPPORT_URL=https://example.com/support
MAILGUN_TIMEOUT=30s
```

## Usage

Inject the `MailService` in your Spring components:

```java
@Service
public class UserService {

    private final MailService mailService;

    public UserService(MailService mailService) {
        this.mailService = mailService;
    }

    public void sendActivationEmail(User user, String activationUrl) {
        Map<String, Object> variables = Map.of(
            "userName", user.getName(),
            "activationUrl", activationUrl
        );

        mailService.sendTemplatedEmail(
                user.getEmail(),
                user.getName(),
                "verify-email",
                variables,
                user.getLangKey() != null ? Locale.forLanguageTag(user.getLangKey()) : Locale.ITALIAN
        );
    }
}
```

## API Reference

### MailService Interface

```java
public interface MailService {
    void sendTemplatedEmail(String toEmail, String toName, String templateName, Map<String, Object> variables, Locale locale);
}
```

## Supported Providers

### Mailgun

The default provider. Sends emails via the Mailgun API.

Templates must be created in your Mailgun dashboard. The library resolves template names with locale suffix (e.g., `verify-email` with `Locale.ITALIAN` becomes `verify-email-it`).

### Fake

A mock provider for testing that logs emails instead of sending them. It prints the template name and variables to the console without requiring actual templates.

```bash
MAIL_PROVIDER=fake
```

## Adding a Custom Provider

1. Implement the `MailService` interface
2. Create a `@Configuration` class with `@ConditionalOnProperty(name = "mail.provider", havingValue = "your-provider")`
3. Set `MAIL_PROVIDER=your-provider`

## Publishing (for maintainers)

JitPack builds automatically when a version is requested. To publish a new version:

```bash
git tag v1.0.0
git push origin v1.0.0
```

## Requirements

- Java 21+
- Spring Boot 4.0+

## License

Apache License 2.0
