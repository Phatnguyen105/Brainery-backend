package com.fudn.brainery.domain.exception;

import com.fudn.brainery.domain.service.MessageResolver;

/**
 * Base type for business-rule failures handled by the presentation advice.
 */
public abstract class BusinessException extends BaseException {

    protected BusinessException(String code, MessageResolver messageResolver, String messageKey, Object... arguments) {
        super(code, messageResolver, messageKey, arguments);
    }
}
