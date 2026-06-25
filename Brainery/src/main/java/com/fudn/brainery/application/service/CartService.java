package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.CartRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CartService {
    private final CartRepository repository;
    public CartService(CartRepository repository) { this.repository = repository; }
    public CartResponse findCart(String userEmail) { return repository.findCart(userEmail); }
    @Transactional public CartResponse addCartItem(String userEmail, UUID courseId) { return repository.addCartItem(userEmail, courseId); }
    @Transactional public CartResponse removeCartItem(String userEmail, UUID courseId) { return repository.removeCartItem(userEmail, courseId); }
    @Transactional public void clearCart(String userEmail) { repository.clearCart(userEmail); }
}
