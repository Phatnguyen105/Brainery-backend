package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class MeControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedMeApis() {
        assertEndpointMappings(MeController.class,
                endpoint("GET", "/api/me")
        );
    }
}
