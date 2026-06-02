package com.fudn.brainery.domain.exception;

import com.fudn.brainery.domain.service.MessageResolver;

public class UnauthorizedException extends BusinessException {
    public UnauthorizedException(MessageResolver messageResolver, String messageKey, Object... arguments) {
        super("UNAUTHORIZED", messageResolver, messageKey, arguments);
    }
}
