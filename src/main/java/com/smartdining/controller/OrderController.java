package com.smartdining.controller;

import com.smartdining.entity.Customer;
import com.smartdining.entity.MenuItem;
import com.smartdining.entity.Order;
import com.smartdining.entity.OrderItem;
import com.smartdining.repository.CustomerRepository;
import com.smartdining.repository.MenuItemRepository;
import com.smartdining.repository.OrderRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
public class OrderController {

    private final MenuItemRepository menuItemRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public OrderController(MenuItemRepository menuItemRepository,
                           CustomerRepository customerRepository,
                           OrderRepository orderRepository) {
        this.menuItemRepository = menuItemRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    // ================= MENU & CART =================

    @GetMapping("/order")
    public String orderPage(@RequestParam(value = "keyword", required = false) String keyword,
                            HttpSession session,
                            Model model) {
        model.addAttribute("title", "Place Your Order");

        if (keyword == null || keyword.isBlank()) {
            session.removeAttribute("lastKeyword");
        } else {
            session.setAttribute("lastKeyword", keyword);
        }

        String activeKeyword = (String) session.getAttribute("lastKeyword");

        List<MenuItem> items;
        if (activeKeyword != null && !activeKeyword.isBlank()) {
            items = menuItemRepository.findByNameContainingIgnoreCase(activeKeyword);
        } else {
            items = menuItemRepository.findAll();
        }

        model.addAttribute("menuItems", items);
        model.addAttribute("keyword", activeKeyword);

        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null) cart = new HashMap<>();
        model.addAttribute("cart", cart);

        return "order";
    }

    @PostMapping("/cart/increase")
    public String increase(@RequestParam("itemId") Long itemId,
                           HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null) cart = new HashMap<>();
        cart.put(itemId, cart.getOrDefault(itemId, 0) + 1);
        session.setAttribute("cart", cart);

        String keyword = (String) session.getAttribute("lastKeyword");
        return (keyword != null && !keyword.isBlank())
                ? "redirect:/order?keyword=" + keyword
                : "redirect:/order";
    }

    @PostMapping("/cart/decrease")
    public String decrease(@RequestParam("itemId") Long itemId,
                           HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart != null && cart.containsKey(itemId)) {
            int qty = cart.get(itemId) - 1;
            if (qty <= 0) {
                cart.remove(itemId);
            } else {
                cart.put(itemId, qty);
            }
            session.setAttribute("cart", cart);
        }

        String keyword = (String) session.getAttribute("lastKeyword");
        return (keyword != null && !keyword.isBlank())
                ? "redirect:/order?keyword=" + keyword
                : "redirect:/order";
    }

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        List<OrderItem> cartItems = new ArrayList<>();
        double total = 0.0;

        if (cart != null) {
            for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
                MenuItem menuItem = menuItemRepository.findById(entry.getKey()).orElse(null);
                if (menuItem != null) {
                    OrderItem oi = new OrderItem();
                    oi.setMenuItem(menuItem);
                    oi.setQuantity(entry.getValue());
                    cartItems.add(oi);
                    total += menuItem.getPrice() * entry.getValue();
                }
            }
        }

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("total", total);
        return "cart";
    }

    @PostMapping("/cart/increaseInCart")
    public String increaseInCart(@RequestParam("itemId") Long itemId,
                                 HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null) cart = new HashMap<>();
        cart.put(itemId, cart.getOrDefault(itemId, 0) + 1);
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    @PostMapping("/cart/decreaseInCart")
    public String decreaseInCart(@RequestParam("itemId") Long itemId,
                                 HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart != null && cart.containsKey(itemId)) {
            int qty = cart.get(itemId) - 1;
            if (qty <= 0) {
                cart.remove(itemId);
            } else {
                cart.put(itemId, qty);
            }
            session.setAttribute("cart", cart);
        }
        return "redirect:/cart";
    }

    // ================= CHECKOUT =================

    @Transactional
    @PostMapping("/cart/checkout")
    public String checkout(@RequestParam String name,
                           @RequestParam String email,
                           HttpSession session,
                           Model model) {

        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            model.addAttribute("message", "Your cart is empty!");
            return "cart";
        }

        // ✅ Find or create customer by email
        Customer customer = customerRepository.findByEmail(email)
                .orElseGet(() -> {
                    Customer newCustomer = new Customer();
                    newCustomer.setName(name);
                    newCustomer.setEmail(email);
                    return customerRepository.save(newCustomer);
                });

        // Create order
        Order order = new Order();
        order.setCustomer(customer);
        order.setStatus("Preparing");

        double total = 0.0;
        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            MenuItem menuItem = menuItemRepository.findById(entry.getKey()).orElse(null);
            if (menuItem != null) {
                OrderItem orderItem = new OrderItem();
                orderItem.setMenuItem(menuItem);
                orderItem.setQuantity(entry.getValue());
                order.addItem(orderItem);
                total += menuItem.getPrice() * entry.getValue();
            }
        }
        order.setTotalPrice(total);
        Order savedOrder = orderRepository.saveAndFlush(order);

        session.removeAttribute("cart");

        model.addAttribute("order", savedOrder);
        return "confirmation";
    }

    // ================= CUSTOMER ORDER TRACKING =================

    @GetMapping("/your-orders")
    public String yourOrdersForm() {
        return "your-orders-login";
    }

    @PostMapping("/your-orders")
    public String yourOrders(@RequestParam String email, Model model) {

        // ✅ First check if customer exists
        Customer customer = customerRepository.findByEmail(email).orElse(null);
        if (customer == null) {
            model.addAttribute("error", "❌ No customer found with this email.");
            return "your-orders-login";
        }

        // ✅ Fetch ONLY today’s orders by email
        List<Order> orders = orderRepository.findTodayOrdersByEmail(email);

        if (orders.isEmpty()) {
            model.addAttribute("error", "⚠️ No orders found today. Please place an order and try again.");
            return "your-orders-login";
        }

        model.addAttribute("orders", orders);
        model.addAttribute("customerEmail", email);
        return "your-orders";
    }

    // ================= ADMIN MARK ORDER DONE =================

    @PostMapping("/admin/order/done/{id}")
    @Transactional
    public String markOrderDone(@PathVariable Long id) {
        orderRepository.findById(id).ifPresent(order -> {
            order.setStatus("Prepared. Waiter is coming");
            orderRepository.save(order);
        });
        return "redirect:/admin/orders";
    }
}
