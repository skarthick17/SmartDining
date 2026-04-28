package com.smartdining.controller;

import com.smartdining.entity.Admin;
import com.smartdining.entity.MenuItem;
import com.smartdining.entity.Order;
import com.smartdining.repository.AdminRepository;
import com.smartdining.repository.MenuItemRepository;
import com.smartdining.repository.OrderRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final MenuItemRepository menuItemRepository;
    private final OrderRepository orderRepository;
    private final AdminRepository adminRepository;

    // Folder to store uploaded images
    private static final String UPLOAD_DIR = "uploads/";

    public AdminController(MenuItemRepository menuItemRepository,
                           OrderRepository orderRepository,
                           AdminRepository adminRepository) {
        this.menuItemRepository = menuItemRepository;
        this.orderRepository = orderRepository;
        this.adminRepository = adminRepository;
    }

    // ================= ADMIN LOGIN =================

    @GetMapping("/login")
    public String adminLoginPage() {
        return "admin-login";
    }

    @PostMapping("/login")
    public String adminLogin(@RequestParam String username,
                             @RequestParam String password,
                             HttpSession session,
                             Model model) {

        Admin admin = adminRepository.findByUsername(username).orElse(null);

        if (admin == null || !admin.getPassword().equals(password)) {
            model.addAttribute("error", "Invalid username or password");
            return "admin-login";
        }

        session.setAttribute("admin", admin);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/dashboard")
    public String adminDashboard(HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }
        return "admin-dashboard";
    }

    @GetMapping("/logout")
    public String adminLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // ================= MENU =================

    @GetMapping("/menu")
    public String viewMenu(@RequestParam(value = "keyword", required = false) String keyword,
                           HttpSession session,
                           Model model) {

        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }

        List<MenuItem> items;
        if (keyword != null && !keyword.isBlank()) {
            items = menuItemRepository.findByNameContainingIgnoreCase(keyword);
        } else {
            items = menuItemRepository.findAll();
        }

        model.addAttribute("title", "Manage Menu");
        model.addAttribute("menuItems", items);
        model.addAttribute("keyword", keyword);
        return "admin-menu";
    }

    @GetMapping("/menu/add")
    public String addMenuForm(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }

        model.addAttribute("title", "Add Menu Item");
        model.addAttribute("menuItem", new MenuItem());
        return "admin-add-menu";
    }

    @PostMapping("/menu/add")
    public String saveMenuItem(@ModelAttribute MenuItem menuItem,
                               @RequestParam("imageFile") MultipartFile file,
                               HttpSession session) throws IOException {

        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }

        if (!file.isEmpty()) {
            String fileName = file.getOriginalFilename();
            Path uploadPath = Paths.get(UPLOAD_DIR);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Files.write(uploadPath.resolve(fileName), file.getBytes());
            menuItem.setImagePath("/uploads/" + fileName);
        }

        menuItemRepository.save(menuItem);
        return "redirect:/admin/menu";
    }

    @GetMapping("/menu/edit/{id}")
    public String editMenuForm(@PathVariable Long id,
                               HttpSession session,
                               Model model) {

        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }

        model.addAttribute("title", "Edit Menu Item");
        model.addAttribute("menuItem", menuItemRepository.findById(id).orElseThrow());
        return "admin-edit-menu";
    }

    @PostMapping("/menu/edit/{id}")
    public String updateMenuItem(@PathVariable Long id,
                                 @ModelAttribute MenuItem menuItem,
                                 @RequestParam("imageFile") MultipartFile file,
                                 HttpSession session) throws IOException {

        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }

        MenuItem existing = menuItemRepository.findById(id).orElseThrow();

        existing.setName(menuItem.getName());
        existing.setDescription(menuItem.getDescription());
        existing.setPrice(menuItem.getPrice());

        if (!file.isEmpty()) {
            String fileName = file.getOriginalFilename();
            Path uploadPath = Paths.get(UPLOAD_DIR);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Files.write(uploadPath.resolve(fileName), file.getBytes());
            existing.setImagePath("/uploads/" + fileName);
        }

        menuItemRepository.save(existing);
        return "redirect:/admin/menu";
    }

    @GetMapping("/menu/delete/{id}")
    public String deleteMenuItem(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }

        menuItemRepository.deleteById(id);
        return "redirect:/admin/menu";
    }

    // ================= ORDERS =================

    @GetMapping("/orders")
    public String viewOrders(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }

        model.addAttribute("title", "Customer Orders");
        model.addAttribute("orders", orderRepository.findAllWithItems());
        return "admin-orders";
    }

    @GetMapping("/orders/{id}")
    public String getOrderDetails(@PathVariable Long id,
                                  HttpSession session,
                                  Model model) {

        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }

        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid order Id: " + id));

        model.addAttribute("title", "Order Details");
        model.addAttribute("order", order);
        return "admin-order-details";
    }

    @PostMapping("/orders/mark-done")
    public String markOrderAsDone(@RequestParam("orderId") Long orderId,
                                  HttpSession session) {

        if (session.getAttribute("admin") == null) {
            return "redirect:/admin/login";
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid order Id: " + orderId));

        order.setStatus("Done");
        orderRepository.save(order);

        return "redirect:/admin/orders/" + orderId;
    }
}
