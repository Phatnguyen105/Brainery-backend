package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.CouponService;
import com.fudn.brainery.presentation.request.CouponRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.CouponResponse;
import com.fudn.brainery.presentation.response.PageResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Coupon admin and validation APIs.
 */
@RestController
@RequestMapping("/api")
public class CouponController extends BaseController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @GetMapping("/admin/coupons")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<CouponResponse>>> list(Pageable pageable) {
        return ok(PageResponse.from(couponService.findCoupons(pageable)));
    }

    @PostMapping("/admin/coupons")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CouponResponse>> create(@Valid @RequestBody CouponRequest request) {
        return created(couponService.createCoupon(request));
    }

    @PutMapping("/admin/coupons/{couponId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CouponResponse>> update(@PathVariable UUID couponId, @Valid @RequestBody CouponRequest request) {
        return ok(couponService.updateCoupon(couponId, request));
    }

    @DeleteMapping("/admin/coupons/{couponId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID couponId) {
        couponService.deleteCoupon(couponId);
        return ok(null);
    }

    @PatchMapping("/admin/coupons/{couponId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CouponResponse>> activate(@PathVariable UUID couponId) {
        return ok(couponService.setCouponActive(couponId, true));
    }

    @PatchMapping("/admin/coupons/{couponId}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CouponResponse>> deactivate(@PathVariable UUID couponId) {
        return ok(couponService.setCouponActive(couponId, false));
    }

    @PostMapping("/coupons/validate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<CouponResponse>> validateCoupon(@Valid @RequestBody CouponRequest request) {
        return ok(couponService.validateCoupon(request));
    }
}
