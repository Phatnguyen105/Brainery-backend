package com.fudn.brainery.application.service;

import com.fudn.brainery.domain.service.MessageResolver;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

/**
 * Resolves localized application messages from messages.properties bundles.
 */
@Service
public class MessageService implements MessageResolver {

    private final MessageSource messageSource;

    public MessageService(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    /**
     * Resolves a message using the locale associated with the current request.
     */
    @Override
    public String getMessage(String key, Object... arguments) {
        return getMessage(key, LocaleContextHolder.getLocale(), arguments);
    }

    /**
     * Resolves and formats a message using an explicitly selected locale.
     */
    public String getMessage(String key, Locale locale, Object... arguments) {
        return messageSource.getMessage(key, arguments, locale);
    }
}
