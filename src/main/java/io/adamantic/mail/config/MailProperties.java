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
     * Config Mailgun (only if provider=mailgun)
     */
    @Valid
    private Mailgun mailgun;

    /**
     * Config Fake (only if provider=fake)
     */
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
    public static class Fake {
        private String from;
    }
}
