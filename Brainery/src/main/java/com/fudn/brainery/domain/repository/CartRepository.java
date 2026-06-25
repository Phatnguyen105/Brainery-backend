package com.fudn.brainery.domain.repository;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
public interface CartRepository { default CartResponse findCart(String userEmail){return CartResponse.empty();} default CartResponse addCartItem(String userEmail, UUID courseId){return CartResponse.empty();} default CartResponse removeCartItem(String userEmail, UUID courseId){return CartResponse.empty();} default void clearCart(String userEmail){} }