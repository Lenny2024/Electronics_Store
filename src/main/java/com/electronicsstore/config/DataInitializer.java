package com.electronicsstore.config;

import com.electronicsstore.model.Category;
import com.electronicsstore.model.User;
import com.electronicsstore.repository.CategoryRepository;
import com.electronicsstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Order(1) 
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public void run(String... args) throws Exception {
        User admin = userRepository.findByUsername("admin").orElse(null);
        if (admin == null) {
            admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@store.com");
            admin.setUserType(User.UserType.ADMIN);
            admin.setCreatedAt(LocalDateTime.now());
            System.out.println("Admin user created: admin / admin");
        } else {
            System.out.println("Admin user found, updating password...");
        }
        admin.setPassword("admin");
        userRepository.save(admin);
        System.out.println("Admin user ready: username='admin', password='admin'");

        String[][] categories = {
            {"Smartphones", "Mobile phones and smartphones"},
            {"TVs", "Televisions and smart TVs"},
            {"Tablets", "Tablet computers and e-readers"},
            {"Laptops", "Laptop computers and notebooks"},
            {"Headphones", "Audio headphones and earbuds"},
            {"Cameras", "Digital cameras and accessories"},
            {"Gaming", "Gaming consoles and accessories"}
        };

        for (String[] cat : categories) {
            if (!categoryRepository.existsByName(cat[0])) {
                Category category = new Category();
                category.setName(cat[0]);
                category.setDescription(cat[1]);
                category.setCreatedAt(LocalDateTime.now());
                categoryRepository.save(category);
            }
        }
        System.out.println("Initial data loaded successfully");
    }
}
