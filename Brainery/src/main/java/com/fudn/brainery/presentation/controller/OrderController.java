package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.OrderService;
import com.fudn.brainery.presentation.request.CheckoutRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.OrderResponse;
import com.fudn.brainery.presentation.response.PageResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Order APIs for checkout, order history, and admin paid marking.
 */
@RestController
@RequestMapping("/api")
public class OrderController extends BaseController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/me/orders/checkout")
    @PreAuthorize("hasAnyRole('STUDENT', 'INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> checkout(Principal principal, @Valid @RequestBody CheckoutRequest request) {
        return created(orderService.checkout(principal.getName(), request));
    }

    @GetMapping("/me/orders")
    @PreAuthorize("hasAnyRole('STUDENT', 'INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> myOrders(Principal principal, Pageable pageable) {
        return ok(PageResponse.from(orderService.findMyOrders(principal.getName(), pageable)));
    }

    @GetMapping("/me/orders/{orderId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> order(Principal principal, @PathVariable UUID orderId) {
        return ok(orderService.findOrder(principal.getName(), orderId));
    }

    @GetMapping("/admin/orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> adminOrders(Pageable pageable) {
        return ok(PageResponse.from(orderService.findAdminOrders(pageable)));
    }

    @GetMapping("/admin/orders/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> adminOrder(@PathVariable UUID orderId) {
        return ok(orderService.findAdminOrder(orderId));
    }

    @PatchMapping("/admin/orders/{orderId}/mark-paid")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> markPaid(@PathVariable UUID orderId) {
        return ok(orderService.markOrderPaid(orderId));
    }
}
