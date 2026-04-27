package io.adamantic.mail.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@ConfigurationProperties(prefix = "mail", ignoreUnknownFields = true)
@Data
@Validated
public class MailProperties {

    @NotBlank
    private String provider;

    /**
     * Classpath base path for local HTML templates (e.g. "templates/mail").
     * When set, templates are rendered locally instead of using provider-side templates.
     * Required for provider=smtp.
     */
    private String templateBasePath;

    @Valid
    private Mailgun mailgun;

    @Valid
    private Smtp smtp;

    @Valid
    private Fake fake = new Fake();

    @Data
    public static class Mailgun {
        private String apiKey;
        private String domain;
        private String baseUrl;
        private String from;
        private String supportUrl;
        private Duration timeout = Duration.ofSeconds(30);
    }

    @Data
    public static class Smtp {
        @NotBlank
        private String from;
    }

    @Data
    public static class Fake {
        private String from;
    }
}