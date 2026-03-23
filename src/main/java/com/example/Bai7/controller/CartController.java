package com.example.Bai7.controller;

import com.example.Bai7.model.CartItem;
import com.example.Bai7.model.Order;
import com.example.Bai7.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private OrderService orderService;

    // ───────── XEM GIỎ HÀNG ─────────
    @SuppressWarnings("unchecked")
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null) cart = new HashMap<>();

        long total = cart.values().stream().mapToLong(CartItem::getSubtotal).sum();

        model.addAttribute("cart", cart);
        model.addAttribute("total", total);
        model.addAttribute("content", "cart/view :: content");
        return "layout";
    }

    // ───────── CẬP NHẬT SỐ LƯỢNG ─────────
    @SuppressWarnings("unchecked")
    @PostMapping("/update/{id}")
    public String updateCart(@PathVariable Long id,
                             @RequestParam int quantity,
                             HttpSession session) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart != null && cart.containsKey(id)) {
            if (quantity <= 0) {
                cart.remove(id);
            } else {
                cart.get(id).setQuantity(quantity);
            }
        }
        return "redirect:/cart";
    }

    // ───────── XÓA 1 SẢN PHẨM KHỎI GIỎ ─────────
    @SuppressWarnings("unchecked")
    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable Long id, HttpSession session) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart != null) cart.remove(id);
        return "redirect:/cart";
    }

    // ───────── TRANG CHECKOUT ─────────
    @GetMapping("/checkout")
    public String checkoutPage(HttpSession session, Model model) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) return "redirect:/cart";

        long total = cart.values().stream().mapToLong(CartItem::getSubtotal).sum();
        model.addAttribute("cart", cart);
        model.addAttribute("total", total);
        model.addAttribute("content", "cart/checkout :: content");
        return "layout";
    }

    // ───────── ĐẶT HÀNG ─────────
    @SuppressWarnings("unchecked")
    @PostMapping("/checkout")
    public String placeOrder(@RequestParam String customerName,
                             HttpSession session,
                             Authentication auth,
                             Model model) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) return "redirect:/cart";

        // Nếu không nhập tên, dùng tên đăng nhập
        if (customerName == null || customerName.isBlank()) {
            customerName = auth.getName();
        }

        Order order = orderService.placeOrder(customerName, cart);
        session.removeAttribute("cart"); // xóa giỏ sau khi đặt hàng

        model.addAttribute("order", order);
        model.addAttribute("content", "cart/order-success :: content");
        return "layout";
    }
}