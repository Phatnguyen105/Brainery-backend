package com.fudn.brainery.domain.repository;

import com.fudn.brainery.presentation.request.CheckoutRequest;
import com.fudn.brainery.presentation.response.OrderResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderRepository {
    OrderResponse checkout(String userEmail, CheckoutRequest request);

    Page<OrderResponse> findMyOrders(String userEmail, Pageable pageable);

    Page<OrderResponse> findAdminOrders(Pageable pageable);

    OrderResponse findOrder(String userEmail, UUID orderId);

    OrderResponse findAdminOrder(UUID orderId);

    OrderResponse markOrderPaid(UUID orderId);
}
