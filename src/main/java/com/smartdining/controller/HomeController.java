package com.smartdining.controller;

import com.smartdining.entity.MenuItem;
import com.smartdining.repository.MenuItemRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    private final MenuItemRepository menuItemRepository;

    public HomeController(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("title", "Welcome to SmartDining");
        return "index";
    }

    @GetMapping("/menu")
    public String menu(
            @RequestParam(value = "keyword", required = false) String keyword,
            Model model) {

        model.addAttribute("title", "Menu");

        List<MenuItem> items;

        if (keyword != null && !keyword.isBlank()) {
            // ✅ Search by dish name only
            items = menuItemRepository.findByNameContainingIgnoreCase(keyword);
        } else {
            // ✅ Show all items
            items = menuItemRepository.findAll();
        }

        model.addAttribute("items", items);
        model.addAttribute("keyword", keyword);

        return "menu";
    }
}
