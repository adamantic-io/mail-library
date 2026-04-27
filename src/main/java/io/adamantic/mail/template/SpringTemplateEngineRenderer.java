package io.adamantic.mail.template;

import org.thymeleaf.context.Context;
import org.thymeleaf.exceptions.TemplateInputException;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Locale;
import java.util.Map;

/**
 * Template renderer backed by Spring Boot's auto-configured SpringTemplateEngine.
 * Supports #{key} i18n resolution via Spring MessageSource and th:* directives.
 *
 * The subPath is the folder inside "classpath:/templates/" where templates live.
 * E.g. if templates are at "classpath:/templates/mail/", set subPath = "mail".
 */
public class SpringTemplateEngineRenderer implements TemplateRenderer {

    private final SpringTemplateEngine templateEngine;
    private final String subPath;

    /**
     * @param templateEngine Spring Boot's SpringTemplateEngine bean
     * @param templateBasePath classpath path including "templates/" prefix (e.g. "templates/mail")
     */
    public SpringTemplateEngineRenderer(SpringTemplateEngine templateEngine, String templateBasePath) {
        this.templateEngine = templateEngine;
        this.subPath = templateBasePath.endsWith("/") ? templateBasePath : templateBasePath + "/";
    }

    @Override
    public String render(String templateName, Locale locale, Map<String, Object> variables) {
        Context ctx = new Context(locale);
        if (variables != null) {
            ctx.setVariables(variables);
        }

        String localizedName = subPath + templateName + "-" + locale.getLanguage().toLowerCase();
        try {
            return templateEngine.process(localizedName, ctx);
        } catch (TemplateInputException e) {
            return templateEngine.process(subPath + templateName, ctx);
        }
    }
}