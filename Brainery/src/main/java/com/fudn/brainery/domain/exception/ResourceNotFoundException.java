package com.fudn.brainery.domain.exception;

import com.fudn.brainery.domain.service.MessageResolver;

/**
 * Reports a missing resource while keeping the explicit exception name used by API use cases.
 */
public class ResourceNotFoundException extends NotFoundException {

    public ResourceNotFoundException(MessageResolver messageResolver, String messageKey, Object... arguments) {
        super(messageResolver, messageKey, arguments);
    }
}