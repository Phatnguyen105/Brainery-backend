package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.CouponRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CouponService {
    private final CouponRepository repository;
    public CouponService(CouponRepository repository) { this.repository = repository; }
    public Page<CouponResponse> findCoupons(Pageable pageable) { return repository.findCoupons(pageable); }
    @Transactional public CouponResponse createCoupon(CouponRequest request) { return repository.createCoupon(request); }
    @Transactional public CouponResponse updateCoupon(UUID couponId, CouponRequest request) { return repository.updateCoupon(couponId, request); }
    @Transactional public void deleteCoupon(UUID couponId) { repository.deleteCoupon(couponId); }
    @Transactional public CouponResponse setCouponActive(UUID couponId, boolean active) { return repository.setCouponActive(couponId, active); }
    public CouponResponse validateCoupon(CouponRequest request) { return repository.validateCoupon(request); }
}
