package com.btth2.service;

import com.btth2.model.dto.request.OrderItemRequest;
import com.btth2.model.dto.request.OrderRequest;
import com.btth2.model.entity.Order;
import com.btth2.model.entity.OrderItem;
import com.btth2.model.entity.Product;
import com.btth2.model.entity.User;
import com.btth2.repository.OrderRepository;
import com.btth2.repository.ProductRepository;
import com.btth2.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // Lấy thông tin user hiện tại đang gọi API qua Token JWT
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin tài khoản đang đăng nhập."));
    }

    @Transactional
    public Order createOrder(OrderRequest request) {
        User user = getCurrentUser();

        Order order = Order.builder()
                .user(user)
                .createdDate(LocalDateTime.now())
                .status("PENDING") // Trạng thái mặc định ban đầu
                .totalMoney(BigDecimal.ZERO)
                .build();

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Sản phẩm ID " + itemReq.getProductId() + " không tồn tại."));

            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            total = total.add(itemTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .priceBuy(product.getPrice())
                    .build();

            orderItems.add(orderItem);
        }

        order.setOrderItems(orderItems);
        order.setTotalMoney(total);

        return orderRepository.save(order);
    }

    public List<Order> getMyOrderHistory() {
        User user = getCurrentUser();
        return orderRepository.findByUser(user);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order updateOrderStatus(Long orderId, String newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng này."));

        // Kiểm tra xem trạng thái mới truyền lên có hợp lệ không
        List<String> validStatuses = List.of("PENDING", "IN_PROGRESS", "DONE", "CANCEL");
        if (!validStatuses.contains(newStatus.toUpperCase())) {
            throw new RuntimeException("Trạng thái không hợp lệ! Chỉ chấp nhận PENDING, IN_PROGRESS, DONE, CANCEL.");
        }

        order.setStatus(newStatus.toUpperCase());
        return orderRepository.save(order);
    }
}
