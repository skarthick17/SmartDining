/*package com.smartdining.config;

 import com.smartdining.entity.MenuItem;
import com.smartdining.repository.MenuItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final MenuItemRepository menuItemRepository;

    public DataLoader(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    public void run(String... args) {
        if (menuItemRepository.count() == 0) {
            menuItemRepository.save(new MenuItem(null, "Nutella MilkShake", "Sip happiness with Nutella magic", 200, null));
        }
    }
} */
package com.smartdining.config;

import com.smartdining.entity.Admin;
import com.smartdining.repository.AdminRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final AdminRepository adminRepository;

    public DataLoader(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    @Override
    public void run(String... args) {

        // Create admin only once
        if (adminRepository.count() == 0) {
            Admin admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            adminRepository.save(admin);
        }
    }
}
