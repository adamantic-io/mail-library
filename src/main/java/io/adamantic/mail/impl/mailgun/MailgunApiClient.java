package io.adamantic.mail.impl.mailgun;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.adamantic.mail.config.MailProperties;
import io.adamantic.mail.exception.MailSendException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

public class MailgunApiClient {

    private static final Logger log = LoggerFactory.getLogger(MailgunApiClient.class);

    private final WebClient webClient;
    private final MailProperties props;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public MailgunApiClient(WebClient webClient, MailProperties props) {
        this.webClient = webClient;
        this.props = props;
    }

    public void sendTemplate(String toEmail, String toName, String fromEmail,
                             String templateName, Map<String, Object> variables) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("from", fromEmail);
        formData.add("to", formatRecipient(toEmail, toName));
        formData.add("template", templateName);

        if (variables != null && !variables.isEmpty()) {
            try {
                String varsJson = objectMapper.writeValueAsString(variables);
                formData.add("h:X-Mailgun-Variables", varsJson);
            } catch (JsonProcessingException e) {
                throw new MailSendException("Failed to serialize template variables", e);
            }
        }

        log.debug("Sending email to {} using template {}", toEmail, templateName);

        try {
            webClient.post()
                .uri("/v3/{domain}/messages", props.getMailgun().getDomain())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData(formData))
                .retrieve()
                .bodyToMono(String.class)
                .timeout(props.getMailgun().getTimeout())
                .block();

            log.debug("Email sent successfully to {}", toEmail);

        } catch (WebClientResponseException e) {
            log.error("Mailgun API error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new MailSendException(
                "Failed to send email: " + e.getStatusCode() + " - " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage());
            throw new MailSendException("Failed to send email to " + toEmail, e);
        }
    }

    private String formatRecipient(String email, String name) {
        if (name != null && !name.isBlank() && !name.equals(email)) {
            return String.format("%s <%s>", name, email);
        }
        return email;
    }
}
