package com.fudn.brainery.domain.exception;

import com.fudn.brainery.domain.service.MessageResolver;

/**
 * Reports a missing domain resource using a localized message key.
 */
public class NotFoundException extends BusinessException {

    public NotFoundException(MessageResolver messageResolver, String messageKey, Object... arguments) {
        super("NOT_FOUND", messageResolver, messageKey, arguments);
    }
}
