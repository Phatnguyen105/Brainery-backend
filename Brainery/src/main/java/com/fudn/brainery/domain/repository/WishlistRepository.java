package com.fudn.brainery.domain.repository;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
public interface WishlistRepository { default List<CourseSummaryResponse> findWishlist(String userEmail){return List.of();} default void addWishlist(String userEmail, UUID courseId){} default void removeWishlist(String userEmail, UUID courseId){} }