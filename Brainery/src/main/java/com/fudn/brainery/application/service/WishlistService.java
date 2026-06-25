package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.WishlistRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class WishlistService {
    private final WishlistRepository repository;
    public WishlistService(WishlistRepository repository) { this.repository = repository; }
    public List<CourseSummaryResponse> findWishlist(String userEmail) { return repository.findWishlist(userEmail); }
    @Transactional public void addWishlist(String userEmail, UUID courseId) { repository.addWishlist(userEmail, courseId); }
    @Transactional public void removeWishlist(String userEmail, UUID courseId) { repository.removeWishlist(userEmail, courseId); }
}
