package com.payment.razorpay.controller;

import com.payment.razorpay.entity.Order;
import com.payment.razorpay.entity.User;
import com.payment.razorpay.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Controller for main pages (home, dashboard).
 * 
 * @author Shivam Srivastav
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final OrderService orderService;

    /**
     * Displays the landing page.
     */
    @GetMapping("/")
    public String homePage() {
        return "index";
    }

    /**
     * Displays the user dashboard with order history.
     */
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal User user, Model model) {
        List<Order> orders = orderService.getUserOrders(user);

        model.addAttribute("user", user);
        model.addAttribute("orders", orders);

        return "dashboard";
    }
}
