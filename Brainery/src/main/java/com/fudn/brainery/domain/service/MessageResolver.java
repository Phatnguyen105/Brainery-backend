package com.fudn.brainery.domain.service;

/**
 * Defines the domain-facing contract for resolving localized message keys.
 */
public interface MessageResolver {

    /**
     * Resolves and formats a localized message for the current request locale.
     */
    String getMessage(String key, Object... arguments);
}
