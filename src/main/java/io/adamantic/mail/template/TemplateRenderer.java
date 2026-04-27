package io.adamantic.mail.template;

import java.util.Locale;
import java.util.Map;

public interface TemplateRenderer {

    /**
     * Renders a template by name and locale with the given variables.
     * Tries "{name}-{lang}.html" first, falls back to "{name}.html".
     *
     * @return rendered HTML string
     */
    String render(String templateName, Locale locale, Map<String, Object> variables);
}