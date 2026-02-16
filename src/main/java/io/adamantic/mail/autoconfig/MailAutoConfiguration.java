package io.adamantic.mail.autoconfig;

import io.adamantic.mail.impl.fake.FakeMailService;
import io.adamantic.mail.MailService;
import io.adamantic.mail.config.MailProperties;
import io.adamantic.mail.impl.mailgun.MailgunApiClient;
import io.adamantic.mail.impl.mailgun.MailgunMailService;
import io.adamantic.mail.impl.mailgun.MailgunWebClientFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.Assert;
import org.springframework.web.reactive.function.client.WebClient;

@AutoConfiguration
@EnableConfigurationProperties(MailProperties.class)
public class MailAutoConfiguration {

    @Configuration
    @ConditionalOnProperty(prefix = "mail", name = "provider", havingValue = "mailgun")
    static class MailgunConfiguration {

        @Bean
        WebClient mailgunWebClient(MailProperties props) {
            Assert.notNull(props.getMailgun(), "mail.mailgun must be configured when provider=mailgun");
            Assert.hasText(props.getMailgun().getApiKey(), "mail.mailgun.api-key is required");
            Assert.hasText(props.getMailgun().getDomain(), "mail.mailgun.domain is required");
            Assert.hasText(props.getMailgun().getBaseUrl(), "mail.mailgun.base-url is required");
            Assert.hasText(props.getMailgun().getFrom(), "mail.mailgun.from is required");
            return MailgunWebClientFactory.create(props);
        }

        @Bean
        MailgunApiClient mailgunApiClient(WebClient mailgunWebClient, MailProperties props) {
            return new MailgunApiClient(mailgunWebClient, props);
        }

        @Bean
        @ConditionalOnMissingBean
        MailService mailService(MailgunApiClient apiClient, MailProperties props) {
            return new MailgunMailService(apiClient, props);
        }
    }

    @Configuration
    @ConditionalOnProperty(prefix = "mail", name = "provider", havingValue = "fake")
    static class FakeConfiguration {

        @Bean
        @ConditionalOnMissingBean
        MailService mailService(MailProperties props) {
            return new FakeMailService(props);
        }
    }
}
