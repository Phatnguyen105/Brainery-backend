package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class NotificationControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedNotificationApis() {
        assertEndpointMappings(NotificationController.class,
                endpoint("GET", "/api/me/notifications"),
                endpoint("PATCH", "/api/me/notifications/{notificationId}/read"),
                endpoint("PATCH", "/api/me/notifications/read-all"),
                endpoint("DELETE", "/api/me/notifications/{notificationId}"),
                endpoint("POST", "/api/admin/notifications")
        );
    }
}
