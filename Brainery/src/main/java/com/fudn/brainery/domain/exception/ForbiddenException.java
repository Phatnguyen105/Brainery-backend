package com.fudn.brainery.domain.exception;

import com.fudn.brainery.domain.service.MessageResolver;

public class ForbiddenException extends BusinessException {
    public ForbiddenException(MessageResolver messageResolver, String messageKey, Object... arguments) {
        super("FORBIDDEN", messageResolver, messageKey, arguments);
    }
}
