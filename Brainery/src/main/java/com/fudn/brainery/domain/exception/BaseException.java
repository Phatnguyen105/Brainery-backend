package com.fudn.brainery.domain.exception;

import com.fudn.brainery.domain.service.MessageResolver;

/**
 * Base application exception carrying a stable API code and a localized message.
 */
public abstract class BaseException extends RuntimeException {

    private final String code;

    /**
     * Resolves the exception message centrally from a bundle key and formatting arguments.
     */
    protected BaseException(String code, MessageResolver messageResolver, String messageKey, Object... arguments) {
        super(messageResolver.getMessage(messageKey, arguments));
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
