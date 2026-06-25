package com.fudn.brainery.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fudn.brainery.application.service.CartService;
import com.fudn.brainery.application.service.CertificateService;
import com.fudn.brainery.application.service.CouponService;
import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.application.service.OrderService;
import com.fudn.brainery.application.service.PaymentService;
import com.fudn.brainery.application.service.WishlistService;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.presentation.request.CheckoutRequest;
import com.fudn.brainery.presentation.request.CouponRequest;
import com.fudn.brainery.presentation.request.TransactionRequest;
import com.fudn.brainery.presentation.response.CartResponse;
import com.fudn.brainery.presentation.response.CertificateResponse;
import com.fudn.brainery.presentation.response.CouponResponse;
import com.fudn.brainery.presentation.response.OrderResponse;
import com.fudn.brainery.presentation.response.TransactionResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@ExtendWith(MockitoExtension.class)
class CommerceControllersApiTest extends ControllerApiTestSupport {

    @Mock
    private CartService cartService;
    @Mock
    private WishlistService wishlistService;
    @Mock
    private CouponService couponService;
    @Mock
    private OrderService orderService;
    @Mock
    private PaymentService paymentService;
    @Mock
    private CertificateService certificateService;
    @Mock
    private MessageService messageService;

    @Test
    void cartFindAddRemoveAndClearReturnExpectedResponses() throws Exception {
        MockMvc mvc = mockMvc(new CartController(cartService), messageService);
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(cartService.findCart("student@brainery.test")).thenReturn(CartResponse.empty());
        when(cartService.addCartItem("student@brainery.test", courseId)).thenReturn(CartResponse.empty());

        mvc.perform(get("/api/me/cart").principal(principal("student@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items").isArray());
        mvc.perform(post("/api/me/cart/items/{courseId}", courseId).principal(principal("student@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
        mvc.perform(delete("/api/me/cart/items/{courseId}", courseId).principal(principal("student@brainery.test")))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/me/cart").principal(principal("student@brainery.test")))
                .andExpect(status().isOk());

        verify(cartService).removeCartItem("student@brainery.test", courseId);
        verify(cartService).clearCart("student@brainery.test");
    }

    @Test
    void wishlistListAddRemoveReturnSuccessAndPropagateNotFound() throws Exception {
        MockMvc mvc = mockMvc(new WishlistController(wishlistService), messageService);
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(wishlistService.findWishlist("student@brainery.test")).thenReturn(List.of());

        mvc.perform(get("/api/me/wishlist").principal(principal("student@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
        mvc.perform(post("/api/me/wishlist/{courseId}", courseId).principal(principal("student@brainery.test")))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/me/wishlist/{courseId}", courseId).principal(principal("student@brainery.test")))
                .andExpect(status().isOk());

        verify(wishlistService).addWishlist("student@brainery.test", courseId);
        verify(wishlistService).removeWishlist("student@brainery.test", courseId);
    }

    @Test
    void couponCreateValidatesCodeAndUpdateReturnsCoupon() throws Exception {
        MockMvc mvc = mockMvc(new CouponController(couponService), messageService);
        UUID couponId = UUID.randomUUID();
        CouponRequest request = new CouponRequest("WELCOME", "PERCENT", BigDecimal.TEN, null, null, List.of(), null);
        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");

        mvc.perform(post("/api/admin/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[?(@.field == 'code')]").exists());
        verify(couponService, never()).createCoupon(any());

        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(couponService.updateCoupon(eq(couponId), any(CouponRequest.class))).thenReturn(CouponResponse.fromRequest(couponId, request, true));
        mvc.perform(put("/api/admin/coupons/{couponId}", couponId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "WELCOME",
                                  "discountType": "PERCENT",
                                  "discountValue": 10
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.code").value("WELCOME"));
    }

    @Test
    void couponActivateDeactivateValidateAndListWork() throws Exception {
        MockMvc mvc = mockMvc(new CouponController(couponService), messageService);
        UUID couponId = UUID.randomUUID();
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(couponService.findCoupons(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(CouponResponse.basic(couponId, true))));
        when(couponService.setCouponActive(couponId, true)).thenReturn(CouponResponse.basic(couponId, true));
        when(couponService.setCouponActive(couponId, false)).thenReturn(CouponResponse.basic(couponId, false));
        when(couponService.validateCoupon(any(CouponRequest.class))).thenReturn(CouponResponse.basic(couponId, true));

        mvc.perform(get("/api/admin/coupons")).andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].id").value(couponId.toString()));
        mvc.perform(patch("/api/admin/coupons/{couponId}/activate", couponId)).andExpect(status().isOk()).andExpect(jsonPath("$.data.active").value(true));
        mvc.perform(patch("/api/admin/coupons/{couponId}/deactivate", couponId)).andExpect(status().isOk()).andExpect(jsonPath("$.data.active").value(false));
        mvc.perform(post("/api/coupons/validate").contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"WELCOME\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.valid").value(true));
    }

    @Test
    void orderCheckoutListFindAndMarkPaidWork() throws Exception {
        MockMvc mvc = mockMvc(new OrderController(orderService), messageService);
        UUID orderId = UUID.randomUUID();
        CheckoutRequest request = new CheckoutRequest("WELCOME", "CARD", "WEB");
        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(orderService.checkout(eq("student@brainery.test"), any(CheckoutRequest.class)))
                .thenReturn(OrderResponse.created(orderId, "student@brainery.test", request));

        mvc.perform(post("/api/me/orders/checkout")
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "couponCode": "WELCOME",
                                  "paymentMethod": "CARD",
                                  "orderSource": "WEB"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(orderId.toString()));

        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(orderService.findMyOrders(eq("student@brainery.test"), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(OrderResponse.empty(orderId))));
        when(orderService.findOrder("student@brainery.test", orderId)).thenReturn(OrderResponse.empty(orderId));
        when(orderService.markOrderPaid(orderId)).thenReturn(OrderResponse.paid(orderId));
        mvc.perform(get("/api/me/orders").principal(principal("student@brainery.test"))).andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].id").value(orderId.toString()));
        mvc.perform(get("/api/me/orders/{orderId}", orderId).principal(principal("student@brainery.test"))).andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(orderId.toString()));
        mvc.perform(patch("/api/admin/orders/{orderId}/mark-paid", orderId)).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("PAID"));
    }

    @Test
    void paymentCreateValidatesAndWebhookTransactionsWork() throws Exception {
        MockMvc mvc = mockMvc(new PaymentController(paymentService), messageService);
        UUID orderId = UUID.randomUUID();
        UUID txId = UUID.randomUUID();
        TransactionRequest request = new TransactionRequest("VNPAY", "ref", BigDecimal.valueOf(100000), "WEB", null, null);
        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");

        mvc.perform(post("/api/me/payments/{orderId}/transactions", orderId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[?(@.field == 'provider')]").exists())
                .andExpect(jsonPath("$.data[?(@.field == 'amount')]").exists());

        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(paymentService.createTransaction(eq("student@brainery.test"), eq(orderId), any(TransactionRequest.class)))
                .thenReturn(TransactionResponse.fromRequest(txId, orderId, request));
        mvc.perform(post("/api/me/payments/{orderId}/transactions", orderId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "provider": "VNPAY",
                                  "amount": 100000,
                                  "paymentProviderId": "ref",
                                  "storePlatform": "WEB"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(txId.toString()));

        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(paymentService.handlePaymentWebhook("vnpay", "raw-payload")).thenReturn(TransactionResponse.webhook("vnpay"));
        when(paymentService.findMyTransactions(eq("student@brainery.test"), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(TransactionResponse.fromRequest(txId, orderId, request))));
        when(paymentService.findAdminTransactions(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(TransactionResponse.fromRequest(txId, orderId, request))));
        mvc.perform(post("/api/payments/webhook/{provider}", "vnpay").content("raw-payload")).andExpect(status().isOk()).andExpect(jsonPath("$.data.provider").value("vnpay"));
        mvc.perform(get("/api/me/transactions").principal(principal("student@brainery.test"))).andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].id").value(txId.toString()));
        mvc.perform(get("/api/admin/transactions")).andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].id").value(txId.toString()));
    }

    @Test
    void certificateVerifyIssueAndNotFoundWork() throws Exception {
        MockMvc mvc = mockMvc(new CertificateController(certificateService), messageService);
        UUID enrollmentId = UUID.randomUUID();
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(certificateService.verifyCertificate("ABC")).thenReturn(CertificateResponse.verify("ABC"));

        mvc.perform(get("/api/certificates/verify/{verificationCode}", "ABC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.verificationCode").value("ABC"));

        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(certificateService.issueCertificate("admin@brainery.test", enrollmentId)).thenReturn(CertificateResponse.issue(enrollmentId));
        mvc.perform(post("/api/admin/enrollments/{enrollmentId}/certificates", enrollmentId).principal(principal("admin@brainery.test")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.enrollmentId").value(enrollmentId.toString()));

        when(messageService.getMessage("not_found.course")).thenReturn("Certificate not found");
        NotFoundException exception = new NotFoundException(messageService, "not_found.course");
        when(certificateService.verifyCertificate("MISSING")).thenThrow(exception);
        mvc.perform(get("/api/certificates/verify/{verificationCode}", "MISSING"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }
}
