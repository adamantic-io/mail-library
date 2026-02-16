package io.adamantic.mail.impl.mailgun;

import io.adamantic.mail.MailService;
import io.adamantic.mail.config.MailProperties;

import java.util.Locale;
import java.util.Map;

public class MailgunMailService implements MailService {

    private final MailgunApiClient apiClient;
    private final MailProperties props;

    public MailgunMailService(MailgunApiClient apiClient, MailProperties props) {
        this.apiClient = apiClient;
        this.props = props;
    }

    @Override
    public void sendTemplatedEmail(String toEmail, String toName, String templateName,
                                   Map<String, Object> variables, Locale locale) {
        String resolvedTemplate = resolveTemplate(templateName, safeLocale(locale));
        apiClient.sendTemplate(toEmail, toName, props.getMailgun().getFrom(), resolvedTemplate, variables);
    }

    private String resolveTemplate(String baseTemplateName, Locale locale) {
        return baseTemplateName + "-" + locale.getLanguage().toLowerCase();
    }

    private Locale safeLocale(Locale locale) {
        return locale != null ? locale : Locale.ENGLISH;
    }
}
