package com.fudn.brainery.presentation.response;

import java.util.UUID;

/**
 * Generic id/name response for categories, tags, and other lookup tables.
 */
public record LookupResponse(UUID id, String name, String slug) {
}
