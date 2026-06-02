package com.fudn.brainery.domain.exception;

import com.fudn.brainery.domain.service.MessageResolver;

/**
 * Reports a conflicting duplicate resource using a localized message key.
 */
public class DuplicateResourceException extends BusinessException {

    public DuplicateResourceException(MessageResolver messageResolver, String messageKey, Object... arguments) {
        super("DUPLICATE_RESOURCE", messageResolver, messageKey, arguments);
    }
}
