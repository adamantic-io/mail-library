# Adamantic Mail Library

A Spring Boot library for sending transactional emails with Mailgun, SMTP, and Spring Boot auto-configuration.

## Features

- Spring Boot auto-configuration
- Mailgun provider implementation
- SMTP provider implementation (via Spring Boot's `JavaMailSender` + Thymeleaf templates)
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
        <version>v1.0.1</version>
    </dependency>
</dependencies>
```

## Configuration

The library uses Spring Boot `@ConfigurationProperties` and reads configuration from environment variables.

### Environment Variables

| Variable                  | Property                  | Description                                                             |
|---------------------------|---------------------------|-------------------------------------------------------------------------|
| `MAIL_PROVIDER`           | `mail.provider`           | Provider: `mailgun`, `smtp`, or `fake`                                  |
| `MAIL_TEMPLATE_BASE_PATH` | `mail.template-base-path` | Classpath template folder (e.g. `templates/mail`); required for `smtp` |
| `MAIL_MAILGUN_FROM`       | `mail.mailgun.from`       | Sender email address (Mailgun)                                          |
| `MAILGUN_API_KEY`         | `mail.mailgun.api-key`    | Mailgun API key                                                         |
| `MAILGUN_DOMAIN`          | `mail.mailgun.domain`     | Mailgun domain                                                          |
| `MAILGUN_BASE_URL`        | `mail.mailgun.base-url`   | Mailgun API base URL                                                    |
| `MAILGUN_SUPPORT_URL`     | `mail.mailgun.support-url` | Support URL for email links                                            |
| `MAILGUN_TIMEOUT`         | `mail.mailgun.timeout`    | API timeout (e.g., `30s`)                                               |
| `MAIL_SMTP_FROM`          | `mail.smtp.from`          | Sender email address (SMTP)                                             |
| `MAIL_FAKE_FROM`          | `mail.fake.from`          | Sender for fake provider                                                |

### Example `.env` file (Mailgun)

```bash
MAIL_PROVIDER=mailgun
MAIL_MAILGUN_FROM=noreply@example.com
MAILGUN_API_KEY=your-mailgun-api-key
MAILGUN_DOMAIN=mg.example.com
MAILGUN_BASE_URL=https://api.mailgun.net
MAILGUN_SUPPORT_URL=https://example.com/support
MAILGUN_TIMEOUT=30s
```

### Example `.env` file (SMTP)

```bash
MAIL_PROVIDER=smtp
MAIL_SMTP_FROM=noreply@example.com
MAIL_TEMPLATE_BASE_PATH=templates/mail

# Standard Spring Boot mail settings
SPRING_MAIL_HOST=smtp.example.com
SPRING_MAIL_PORT=587
SPRING_MAIL_USERNAME=your-username
SPRING_MAIL_PASSWORD=your-password
SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH=true
SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE=true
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

### SMTP

Sends emails via any standard SMTP server using Spring Boot's `JavaMailSender`. Templates are rendered locally with Thymeleaf before sending.

**Required dependencies** (in addition to `mail-library`):

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
```

**Template resolution**

Templates are looked up on the classpath under the folder specified by `mail.template-base-path`. For a template named `verify-email` with locale `it`, the renderer tries:

1. `{template-base-path}/verify-email-it.html`
2. `{template-base-path}/verify-email.html` (fallback)

The email subject is taken from the `subject` key in the variables map, or extracted from the HTML `<title>` tag if the key is absent.

**Example structure**

```
src/main/resources/
  templates/
    mail/
      verify-email-it.html
      verify-email-en.html
      reset-password.html
```

With `mail.template-base-path=templates/mail`.

**Minimal configuration**

```yaml
mail:
  provider: smtp
  smtp:
    from: noreply@example.com
  template-base-path: templates/mail

spring:
  mail:
    host: smtp.example.com
    port: 587
    username: your-username
    password: your-password
    properties:
      mail.smtp.auth: true
      mail.smtp.starttls.enable: true
```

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
# 1. Bump version in pom.xml, build.sh, and README.md
# 2. Commit and tag
git add pom.xml build.sh README.md
git commit -m "chore: bump version to vX.Y.Z"
git tag vX.Y.Z
git push origin master --tags
```

## Requirements

- Java 21+
- Spring Boot 4.0+

## License

Apache License 2.0
