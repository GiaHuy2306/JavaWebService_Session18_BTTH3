package com.btth2.repository;

import com.btth2.model.entity.Order;
import com.btth2.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user); // Tìm lịch sử đơn hàng theo User
}
