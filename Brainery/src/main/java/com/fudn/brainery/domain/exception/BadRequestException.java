package com.fudn.brainery.domain.exception;

import com.fudn.brainery.domain.service.MessageResolver;

/**
 * Reports invalid client input using a localized message key.
 */
public class BadRequestException extends BusinessException {

    public BadRequestException(MessageResolver messageResolver, String messageKey, Object... arguments) {
        super("BAD_REQUEST", messageResolver, messageKey, arguments);
    }
}
