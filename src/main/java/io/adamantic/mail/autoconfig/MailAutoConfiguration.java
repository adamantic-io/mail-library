package io.adamantic.mail.autoconfig;

import io.adamantic.mail.MailService;
import io.adamantic.mail.config.MailProperties;
import io.adamantic.mail.impl.fake.FakeMailService;
import io.adamantic.mail.impl.mailgun.MailgunApiClient;
import io.adamantic.mail.impl.mailgun.MailgunMailService;
import io.adamantic.mail.impl.mailgun.MailgunWebClientFactory;
import io.adamantic.mail.impl.smtp.SmtpMailService;
import io.adamantic.mail.template.SpringTemplateEngineRenderer;
import io.adamantic.mail.template.TemplateRenderer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.util.Assert;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Optional;

@AutoConfiguration
@EnableConfigurationProperties(MailProperties.class)
public class MailAutoConfiguration {

    @Configuration
    @ConditionalOnClass(name = "org.thymeleaf.spring6.SpringTemplateEngine")
    @ConditionalOnProperty(prefix = "mail", name = "template-base-path")
    static class SpringThymeleafTemplateConfiguration {

        @Bean
        @ConditionalOnMissingBean(TemplateRenderer.class)
        TemplateRenderer templateRenderer(org.thymeleaf.spring6.SpringTemplateEngine engine,
                                          MailProperties props) {
            return new SpringTemplateEngineRenderer(engine, props.getTemplateBasePath());
        }
    }

    @Configuration
    @ConditionalOnClass(JavaMailSender.class)
    @ConditionalOnProperty(prefix = "mail", name = "provider", havingValue = "smtp")
    static class SmtpConfiguration {

        @Bean
        @ConditionalOnMissingBean
        MailService mailService(JavaMailSender mailSender, MailProperties props,
                                Optional<TemplateRenderer> templateRenderer) {
            Assert.notNull(props.getSmtp(), "mail.smtp must be configured when provider=smtp");
            Assert.hasText(props.getSmtp().getFrom(), "mail.smtp.from is required");
            TemplateRenderer renderer = templateRenderer.orElseThrow(() ->
                    new IllegalStateException(
                            "mail.template-base-path is required when provider=smtp"));
            return new SmtpMailService(mailSender, renderer, props.getSmtp().getFrom());
        }
    }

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