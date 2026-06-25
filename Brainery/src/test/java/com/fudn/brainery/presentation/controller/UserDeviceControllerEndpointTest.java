package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class UserDeviceControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedUserDeviceApis() {
        assertEndpointMappings(UserDeviceController.class,
                endpoint("GET", "/api/me/devices"),
                endpoint("POST", "/api/me/devices"),
                endpoint("DELETE", "/api/me/devices/{deviceId}")
        );
    }
}
