package io.adamantic.mail;

import io.adamantic.mail.exception.MailSendException;

import java.util.Locale;
import java.util.Map;

public interface MailService {

    /**
     * Sends a templated email.
     * The template name will be resolved to: {templateName}-{languageCode}
     * (e.g., "activation-email" with Locale.ITALIAN becomes "activation-email-it")
     *
     * @param toEmail      recipient email address
     * @param toName       recipient display name (can be null)
     * @param templateName base template name (without language suffix)
     * @param variables    template variables
     * @param locale       locale for template resolution (defaults to ENGLISH if null)
     * @throws MailSendException if the email cannot be sent
     */
    void sendTemplatedEmail(String toEmail, String toName, String templateName, Map<String, Object> variables, Locale locale);
}
