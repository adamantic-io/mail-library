package io.adamantic.mail.impl.smtp;

import io.adamantic.mail.MailService;
import io.adamantic.mail.exception.MailSendException;
import io.adamantic.mail.template.TemplateRenderer;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SmtpMailService implements MailService {

    private static final Logger log = LoggerFactory.getLogger(SmtpMailService.class);
    private static final Pattern TITLE_PATTERN =
        Pattern.compile("<title[^>]*>(.*?)</title>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private final JavaMailSender mailSender;
    private final TemplateRenderer templateRenderer;
    private final String from;

    public SmtpMailService(JavaMailSender mailSender, TemplateRenderer templateRenderer, String from) {
        this.mailSender = mailSender;
        this.templateRenderer = templateRenderer;
        this.from = from;
    }

    @Override
    public void sendTemplatedEmail(String toEmail, String toName, String templateName,
                                   Map<String, Object> variables, Locale locale) {
        Locale safeLocale = locale != null ? locale : Locale.ENGLISH;

        String html = templateRenderer.render(templateName, safeLocale, variables);
        String subject = extractSubject(variables, html);

        log.debug("Sending SMTP email to {} with subject '{}'", toEmail, subject);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(from);
            if (toName != null && !toName.isBlank() && !toName.equals(toEmail)) {
                helper.setTo(new InternetAddress(toEmail, toName, "UTF-8"));
            } else {
                helper.setTo(toEmail);
            }
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
            log.debug("SMTP email sent successfully to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send SMTP email to {}: {}", toEmail, e.getMessage());
            throw new MailSendException("Failed to send email to " + toEmail, e);
        }
    }

    private String extractSubject(Map<String, Object> variables, String html) {
        if (variables != null && variables.containsKey("subject")) {
            return String.valueOf(variables.get("subject"));
        }
        Matcher m = TITLE_PATTERN.matcher(html);
        return m.find() ? m.group(1).trim() : "";
    }
}