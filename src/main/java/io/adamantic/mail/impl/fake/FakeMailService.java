package io.adamantic.mail.impl.fake;

import io.adamantic.mail.MailService;
import io.adamantic.mail.config.MailProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;

public class FakeMailService implements MailService {

    private static final Logger log = LoggerFactory.getLogger(FakeMailService.class);
    private static final int WIDTH = 72;

    private final MailProperties props;

    public FakeMailService(MailProperties props) {
        this.props = props;
    }

    @Override
    public void sendTemplatedEmail(
            String toEmail,
            String toName,
            String templateName,
            Map<String, Object> variables,
            Locale locale
    ) {
        Locale safeLocale = (locale != null ? locale : Locale.ENGLISH);
        String resolvedTemplate = templateName + "-" + safeLocale.getLanguage().toLowerCase();

        String from = props.getFake() != null ? props.getFake().getFrom() : "fake@localhost";
        String to = (toName != null ? toName + " <" + toEmail + ">" : toEmail);

        String formatted = formatFakeMail(
                props.getProvider(),
                from,
                to,
                safeLocale,
                templateName,
                resolvedTemplate,
                variables
        );

        System.out.print(formatted);
        log.info("FAKE_MAIL to={} template={} resolvedTemplate={} vars={}",
                toEmail, templateName, resolvedTemplate, variables);
    }

    private String formatFakeMail(
            String provider,
            String from,
            String to,
            Locale locale,
            String templateName,
            String resolvedTemplate,
            Map<String, Object> variables
    ) {
        StringBuilder sb = new StringBuilder(2048);

        String title = " FAKE MAIL ";
        String border = "=".repeat(WIDTH);
        String separator = "-".repeat(WIDTH);

        sb.append("\n").append(border).append("\n");
        sb.append(center(title)).append("\n");
        sb.append(border).append("\n");

        appendField(sb, "Timestamp", Instant.now().toString());
        appendField(sb, "Provider", provider);
        appendField(sb, "From", from);
        appendField(sb, "To", to);
        appendField(sb, "Locale", locale.toString());
        appendField(sb, "Template", templateName);
        appendField(sb, "Resolved", resolvedTemplate);

        sb.append(separator).append("\n");
        sb.append("Variables:\n");

        if (variables == null || variables.isEmpty()) {
            sb.append("  (none)\n");
        } else {
            variables.forEach((k, v) ->
                    sb.append("  • ").append(String.format("%-20s", k)).append(" = ").append(v).append("\n")
            );
        }

        sb.append(border).append("\n");

        return sb.toString();
    }

    private void appendField(StringBuilder sb, String label, String value) {
        sb.append(String.format("  %-12s : %s%n", label, value));
    }

    private String center(String text) {
        int padding = Math.max(0, (FakeMailService.WIDTH - text.length()) / 2);
        return " ".repeat(padding) + text;
    }
}
