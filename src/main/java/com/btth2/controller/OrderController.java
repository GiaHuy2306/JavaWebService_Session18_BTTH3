package com.btth2.controller;

import com.btth2.model.entity.Order;
import com.btth2.model.dto.request.OrderRequest;
import com.btth2.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // 1. Đặt hàng (Chỉ CUSTOMER / USER mới đặt được)
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequest request) {
        return ResponseEntity.ok(orderService.createOrder(request));
    }

    // 2. Xem lịch sử đơn hàng của chính mình (Chỉ CUSTOMER / USER)
    @GetMapping("/my")
    public ResponseEntity<List<Order>> getMyOrders() {
        return ResponseEntity.ok(orderService.getMyOrderHistory());
    }

    // 3. Xem tất cả đơn hàng (Chỉ STAFF và ADMIN)
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // 4. Cập nhật trạng thái đơn hàng (Chỉ STAFF hoặc ADMIN)
    @PutMapping("/{id}")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> statusRequest) {
        String newStatus = statusRequest.get("status");
        return ResponseEntity.ok(orderService.updateOrderStatus(id, newStatus));
    }
}
