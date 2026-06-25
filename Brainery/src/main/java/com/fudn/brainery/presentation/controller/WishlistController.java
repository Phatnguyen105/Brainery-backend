package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.WishlistService;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
import java.security.Principal;
import java.util.List;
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
 * Wishlist APIs scoped to the current student.
 */
@RestController
@RequestMapping("/api/me/wishlist")
@PreAuthorize("hasAnyRole('STUDENT', 'INSTRUCTOR', 'ADMIN')")
public class WishlistController extends BaseController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CourseSummaryResponse>>> list(Principal principal) {
        return ok(wishlistService.findWishlist(principal.getName()));
    }

    @PostMapping("/{courseId}")
    public ResponseEntity<ApiResponse<Void>> add(Principal principal, @PathVariable UUID courseId) {
        wishlistService.addWishlist(principal.getName(), courseId);
        return ok(null);
    }

    @DeleteMapping("/{courseId}")
    public ResponseEntity<ApiResponse<Void>> remove(Principal principal, @PathVariable UUID courseId) {
        wishlistService.removeWishlist(principal.getName(), courseId);
        return ok(null);
    }
}
