package com.electronicsstore.config;

import com.electronicsstore.model.Category;
import com.electronicsstore.model.Product;
import com.electronicsstore.model.User;
import com.electronicsstore.repository.CategoryRepository;
import com.electronicsstore.repository.ProductRepository;
import com.electronicsstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@Order(2)
public class SampleDataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        createTestAccounts();
        createSampleProducts();
        System.out.println("Sample data initialized successfully.");
    }

    private void createTestAccounts() {
        String[][] sellers = {
            {"techseller1", "techseller1@example.com", "seller123", "TechSeller Pro"},
            {"electronics_hub", "hub@electronics.com", "seller123", "Electronics Hub"},
            {"gadgetworld", "info@gadgetworld.com", "seller123", "Gadget World"}
        };

        for (String[] sellerData : sellers) {
            if (!userRepository.existsByUsername(sellerData[0])) {
                User seller = new User();
                seller.setUsername(sellerData[0]);
                seller.setEmail(sellerData[1]);
                seller.setPassword(sellerData[2]);
                seller.setUserType(User.UserType.SELLER);
                seller.setCreatedAt(LocalDateTime.now());
                userRepository.save(seller);
                System.out.println("Created seller: " + sellerData[0]);
            }
        }

        String[][] clients = {
            {"john_doe", "john.doe@email.com", "client123", "John Doe"},
            {"jane_smith", "jane.smith@email.com", "client123", "Jane Smith"},
            {"mike_wilson", "mike.wilson@email.com", "client123", "Mike Wilson"},
            {"sarah_jones", "sarah.jones@email.com", "client123", "Sarah Jones"}
        };

        for (String[] clientData : clients) {
            if (!userRepository.existsByUsername(clientData[0])) {
                User client = new User();
                client.setUsername(clientData[0]);
                client.setEmail(clientData[1]);
                client.setPassword(clientData[2]);
                client.setUserType(User.UserType.CLIENT);
                client.setCreatedAt(LocalDateTime.now());
                userRepository.save(client);
                System.out.println("Created client: " + clientData[0]);
            }
        }
    }

    private void createSampleProducts() {
        var categories = categoryRepository.findAll();
        if (categories.isEmpty()) {
            System.out.println("No categories found. Skipping product creation.");
            return;
        }

        var sellers = userRepository.findAll().stream()
            .filter(u -> u.getUserType() == User.UserType.SELLER)
            .toList();
        
        if (sellers.isEmpty()) {
            System.out.println("No sellers found. Skipping product creation.");
            return;
        }

        int sellerIndex = 0;

        String[][][] productsByCategory = {
            {
                {"iPhone 17 Pro", "Latest iPhone with A19 Pro chip, 256GB storage, 12GB RAM", "999.99", "25", "https://lcdn.altex.ro/media/catalog/product/i/p/iphone_17_pro_cosmic_orange_pdp_image_position_1_ce_ww_5a609b96.jpg"},
                {"Samsung Galaxy S25 Ultra", "Flagship Android phone with 256GB, 50MP camera, 5G", "899.99", "30", "https://lcdn.altex.ro/media/catalog/product/t/e/telefon_samsung_galaxy_s25_ultra_titanium_black_12_3a17e164.jpg"},
                {"Google Pixel 10 Pro", "Pure Android experience, 256GB, 12GB RAM, 5G", "699.99", "20", "https://s13emagst.akamaized.net/products/100990/100989842/images/res_f47f2f1252c074b8353b67fb89a55420.jpg"}
            },
            {
                {"Sony 65\" 4K Smart TV", "65-inch 4K UHD LED Smart TV with HDR, Android TV", "899.99", "15", "https://lcdn.altex.ro/media/catalog/product/u/h/uhdkd65x85kaep_fscreen_ce241720.jpg"},
                {"LG 55\" OLED TV", "55-inch OLED 4K Smart TV with Dolby Vision, webOS", "1299.99", "12", "https://i5.walmartimages.com/seo/LG-55-Class-4K-UHD-OLED-Web-OS-Smart-TV-with-Dolby-Vision-C4-Series-OLED55C4PUA_76d44f1c-89bd-41ab-ae13-8c78567b1268.12843cefdedbfe37c00fbc653f73946a.jpeg?odnHeight=768&odnWidth=768&odnBg=FFFFFF"},
                {"Samsung 75\" QLED TV", "75-inch QLED 4K Smart TV with Quantum HDR, Tizen OS", "1999.99", "8", "https://s13emagst.akamaized.net/products/68865/68864106/images/res_521d1996de57925ccebb67b791a07cba.jpg"}
            },
            {
                {"iPad Air 256GB", "10.9-inch iPad Air with M2 chip, 256GB storage, Wi-Fi", "749.99", "18", "https://s13emagst.akamaized.net/products/71017/71016784/images/res_85a50a37c70609b302c3a8eac2b760b7.jpg?width=720&height=720&hash=78F26913992604C609BC82400D7F23DB"},
                {"Samsung Galaxy Tab S9", "12.4-inch Android tablet, 256GB, S Pen included", "849.99", "15", "https://s13emagst.akamaized.net/products/58734/58733503/images/res_539ac39506d70c912a09dc46990403db.jpg"},
                {"Microsoft Surface Pro 9", "13-inch 2-in-1 tablet, Intel Core i5, 256GB SSD", "999.99", "10", "https://lcdn.altex.ro/media/catalog/product/m/i/microsoft_surface_pro_9_sapphire_2_4de5d44a.jpg"}
            },
            {
                {"MacBook Pro 14\" M3", "14-inch MacBook Pro with M3 chip, 512GB SSD, 16GB RAM", "1999.99", "12", "https://s13emagst.akamaized.net/products/62928/62927770/images/res_4ed0f47968aff16650d48c739dd0d22d.jpg"},
                {"Dell XPS 15", "15.6-inch laptop, Intel i7, 16GB RAM, 512GB SSD, OLED display", "1499.99", "15", "https://lcdn.altex.ro/media/catalog/product/X/P/XPS-15-9510-Silver_1.jpg"},
                {"Lenovo ThinkPad X1 Carbon", "14-inch business laptop, Intel i7, 16GB RAM, 512GB SSD", "1299.99", "20", "https://lcdn.altex.ro/media/catalog/product/l/e/lenovo_thinkpad_x1_carbon_gen_10_1_1ba74417.jpg"}
            },
            {
                {"Sony WH-1000XM5", "Premium noise-canceling wireless headphones, 30hr battery", "399.99", "25", "https://lcdn.altex.ro/media/catalog/product/1/_/1_WH-1000XM5_standard_black-Large.jpg"},
                {"Apple AirPods Pro 3", "Active noise cancellation, spatial audio, MagSafe charging case", "249.99", "40", "https://s13emagst.akamaized.net/products/102926/102925881/images/res_9ece9931dcc5bbfd309ee2bb6bcadb79.jpg"},
                {"Bose QuietComfort 45", "Premium noise-canceling headphones, 24hr battery life", "329.99", "30", "https://lcdn.altex.ro/media/catalog/product/C/a/Casti_BOSE_QuietComfort_45_Bluetooth_On-Ear_Microfon_Noise_Cancelling_Black_1_.jpg"}
            },
            {
                {"Canon EOS R6 Mark II", "Full-frame mirrorless camera, 24.2MP, 4K video", "2499.99", "8", "https://fstudio.vtexassets.com/arquivos/ids/967002/EOS-R5-II-1.jpg?v=638568086603500000"},
                {"Sony Alpha 7 IV", "Full-frame mirrorless camera, 33MP, 4K 60p video", "2699.99", "6", "https://s13emagst.akamaized.net/products/41291/41290328/images/res_c4d7ddf5aab8b92fc9c18f2284fff5a9.jpg?width=720&height=720&hash=F768A90EA66D205121D31D69855776BA"},
                {"Nikon Z6 III", "Full-frame mirrorless camera, 24.5MP, 6K video recording", "2399.99", "7", "https://p1.akcdn.net/full/1301084071.nikon-z6-iii-body-voa130ae.jpg"}
            },
            {
                {"PlayStation 5", "Next-gen gaming console, 2TB SSD, 4K gaming", "499.99", "15", "https://lcdn.altex.ro/media/catalog/product/c/o/consola_ps5_pro_digital_edition_2tb_01_ec1175c3.jpg"},
                {"Xbox Series X", "Next-gen console, 1TB SSD, 4K 120fps gaming", "499.99", "18", "https://cdn.mos.cms.futurecdn.net/v2/t:0,l:0,cw:1920,ch:1080,q:80,w:1920/73sXr4f93ux2KTVhFjWJFV.jpg"},
                {"Nintendo Switch OLED", "Handheld/console hybrid, 7-inch OLED screen, 64GB", "349.99", "22", "https://assets.nintendo.com/image/upload/ar_16:9,c_lpad,w_1240/b_white/f_auto/q_auto/ncom/en_US/products/hardware/nintendo-switch-oled-model-white-set/115461-switch-oled-white-boxart-1200x675"}
            }
        };

        String[] categoryNames = {"Smartphones", "TVs", "Tablets", "Laptops", "Headphones", "Cameras", "Gaming"};
        
        for (int catIdx = 0; catIdx < categoryNames.length && catIdx < productsByCategory.length; catIdx++) {
            final String categoryName = categoryNames[catIdx];
            Category category = categories.stream()
                .filter(c -> c.getName().equals(categoryName))
                .findFirst()
                .orElse(null);
            
            if (category == null) continue;

            String[][] products = productsByCategory[catIdx];
            for (String[] productData : products) {
                if (productRepository.findByName(productData[0]).isEmpty()) {
                    Product product = new Product();
                    product.setName(productData[0]);
                    product.setDescription(productData[1]);
                    product.setPrice(new BigDecimal(productData[2]));
                    product.setStockQuantity(Integer.parseInt(productData[3]));
                    product.setImageUrl(productData[4]);
                    product.setCategory(category);
                    product.setSeller(sellers.get(sellerIndex % sellers.size()));
                    product.setCreatedAt(LocalDateTime.now());
                    product.setUpdatedAt(LocalDateTime.now());
                    productRepository.save(product);
                    System.out.println("Created product: " + productData[0]);
                }
            }
            sellerIndex++;
        }
    }
}
