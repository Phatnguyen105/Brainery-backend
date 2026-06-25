package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.CartService;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.CartResponse;
import java.security.Principal;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Cart APIs scoped to the current student.
 */
@RestController
@RequestMapping("/api/me/cart")
@PreAuthorize("hasAnyRole('STUDENT', 'INSTRUCTOR', 'ADMIN')")
public class CartController extends BaseController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> findCart(Principal principal) {
        return ok(cartService.findCart(principal.getName()));
    }

    @PostMapping("/items/{courseId}")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(Principal principal, @PathVariable UUID courseId) {
        return ok(cartService.addCartItem(principal.getName(), courseId));
    }

    @DeleteMapping("/items/{courseId}")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(Principal principal, @PathVariable UUID courseId) {
        return ok(cartService.removeCartItem(principal.getName(), courseId));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clear(Principal principal) {
        cartService.clearCart(principal.getName());
        return ok(null);
    }
}
