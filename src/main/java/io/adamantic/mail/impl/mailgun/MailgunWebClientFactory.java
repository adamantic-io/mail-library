package io.adamantic.mail.impl.mailgun;

import io.adamantic.mail.config.MailProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class MailgunWebClientFactory {

    private MailgunWebClientFactory() {}

    public static WebClient create(MailProperties props) {
        String basic = "api:" + props.getMailgun().getApiKey();
        String auth = "Basic " + Base64.getEncoder().encodeToString(basic.getBytes(StandardCharsets.UTF_8));

        return WebClient.builder()
                .baseUrl(props.getMailgun().getBaseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, auth)
                .build();
    }
}
