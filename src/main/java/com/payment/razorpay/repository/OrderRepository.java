package com.payment.razorpay.repository;

import com.payment.razorpay.entity.Order;
import com.payment.razorpay.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Order entity operations.
 * 
 * @author Shivam Srivastav
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserOrderByCreatedAtDesc(User user);

    Optional<Order> findByRazorpayOrderId(String razorpayOrderId);

    Optional<Order> findByIdAndUser(Long id, User user);
}
