package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.OrderRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class OrderService {
    private final OrderRepository repository;
    public OrderService(OrderRepository repository) { this.repository = repository; }
    @Transactional public OrderResponse checkout(String userEmail, CheckoutRequest request) { return repository.checkout(userEmail, request); }
    public Page<OrderResponse> findMyOrders(String userEmail, Pageable pageable) { return repository.findMyOrders(userEmail, pageable); }
    public Page<OrderResponse> findAdminOrders(Pageable pageable) { return repository.findAdminOrders(pageable); }
    public OrderResponse findOrder(String userEmail, UUID orderId) { return repository.findOrder(userEmail, orderId); }
    public OrderResponse findAdminOrder(UUID orderId) { return repository.findAdminOrder(orderId); }
    @Transactional public OrderResponse markOrderPaid(UUID orderId) { return repository.markOrderPaid(orderId); }
}
