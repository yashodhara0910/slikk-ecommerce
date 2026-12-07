package com.ecommerce.ecommerce.config;

import com.ecommerce.ecommerce.entity.*;
import com.ecommerce.ecommerce.entity.enums.Gender;
import com.ecommerce.ecommerce.entity.enums.Role;
import com.ecommerce.ecommerce.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UserRepository userRepository,
            CartRepository cartRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUsers();
        if (categoryRepository.count() == 0) {
            seedCatalog();
        }
    }

    private void seedUsers() {
        if (!userRepository.existsByEmailIgnoreCase("admin@slikk.in")) {
            User admin = new User();
            admin.setFullName("Slikk Admin");
            admin.setEmail("admin@slikk.in");
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
            admin.setPhone("+91 9876543210");
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            admin = userRepository.save(admin);

            Cart c = new Cart();
            c.setUser(admin);
            cartRepository.save(c);
        }

        if (!userRepository.existsByEmailIgnoreCase("riya@slikk.in")) {
            User customer = new User();
            customer.setFullName("Riya Sharma");
            customer.setEmail("riya@slikk.in");
            customer.setPasswordHash(passwordEncoder.encode("Customer@123"));
            customer.setPhone("+91 9123456780");
            customer.setRole(Role.CUSTOMER);
            customer.setActive(true);
            customer = userRepository.save(customer);

            Cart c = new Cart();
            c.setUser(customer);
            cartRepository.save(c);
        }
    }

    private void seedCatalog() {
        Category menTees = saveCategory("Oversized Tees", "oversized-tees-men", Gender.MEN,
                "Drop-shoulder boxy silhouettes in heavyweight 240 GSM cotton.",
                "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=800&q=80");
        Category menCargos = saveCategory("Cargo & Trousers", "cargo-trousers-men", Gender.MEN,
                "Utility cargos and relaxed pleated trousers built for movement.",
                "https://images.unsplash.com/photo-1624378439575-d8705ad7ae80?auto=format&fit=crop&w=800&q=80");
        Category menJackets = saveCategory("Denim & Jackets", "denim-jackets-men", Gender.MEN,
                "Structured varsity bombers, cropped denim, and utility overshirts.",
                "https://images.unsplash.com/photo-1551028719-00167b16eac5?auto=format&fit=crop&w=800&q=80");
        Category womenDresses = saveCategory("Dresses & Co-ords", "dresses-coords-women", Gender.WOMEN,
                "Ribbed bodycons, satin slip dresses, and matching street co-ord sets.",
                "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=800&q=80");
        Category womenTops = saveCategory("Crop Tops & Shirts", "crop-tops-women", Gender.WOMEN,
                "Corset tops, crisp poplin shirts, and effortless everyday layers.",
                "https://images.unsplash.com/photo-1564257631407-4deb1f99d992?auto=format&fit=crop&w=800&q=80");
        Category womenDenim = saveCategory("Wide-Leg Denim", "wide-leg-denim-women", Gender.WOMEN,
                "High-rise relaxed jeans, baggy cargos, and tailored trousers.",
                "https://images.unsplash.com/photo-1541099649105-f69ad21f3246?auto=format&fit=crop&w=800&q=80");
        Category unisexHoodies = saveCategory("Streetwear Hoodies", "streetwear-hoodies-unisex", Gender.UNISEX,
                "420 GSM French terry hoodies and washed zip-ups.",
                "https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&w=800&q=80");

        saveProduct(
                "Noir Heavyweight Boxy Tee", "noir-heavyweight-boxy-tee", "SLIKK STUDIO",
                "Crafted from 240 GSM combed cotton with a dropped shoulder and thick ribbed neckline. Pre-shrunk for a clean street drape.",
                new BigDecimal("1299.00"), 20, Gender.MEN, menTees, 42,
                "S,M,L,XL", "Obsidian Black,Chalk White,Espresso", "100% Combed Cotton (240 GSM)",
                true, true,
                List.of(
                        "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1583743814966-8936f5b7be1a?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Acid-Wash Graphic Drop Tee", "acid-wash-graphic-drop-tee", "SLIKK DROP",
                "Vintage enzyme-washed oversized tee featuring tonal back typography and raw-edge hem detailing.",
                new BigDecimal("1499.00"), 15, Gender.MEN, menTees, 28,
                "S,M,L,XL", "Charcoal Wash,Washed Olive", "100% Organic Cotton",
                false, true,
                List.of(
                        "https://images.unsplash.com/photo-1576566588028-4147f3842f27?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1503341504253-dff4815485f1?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Tactical Parachute Cargo Pants", "tactical-parachute-cargo-pants", "SLIKK UTILITY",
                "Relaxed-fit utility cargos with gusseted bellows pockets, adjustable ankle toggles, and articulated knees.",
                new BigDecimal("2499.00"), 25, Gender.MEN, menCargos, 30,
                "28,30,32,34,36", "Olive Khaki,Jet Black,Stone", "Cotton-Nylon Ripstop",
                true, true,
                List.of(
                        "https://images.unsplash.com/photo-1624378439575-d8705ad7ae80?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1473966968600-fa801b869a1a?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Cropped Leather Moto Jacket", "cropped-leather-moto-jacket", "SLIKK ATELIER",
                "Boxy cropped vegan-leather jacket with matte silver hardware, storm collar, and quilted satin lining.",
                new BigDecimal("4999.00"), 20, Gender.MEN, menJackets, 14,
                "S,M,L,XL", "Matte Black,Espresso Brown", "Premium Vegan Leather",
                true, false,
                List.of(
                        "https://images.unsplash.com/photo-1551028719-00167b16eac5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1520975954732-35dd22299614?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Raw Selvedge Overshirt", "raw-selvedge-overshirt", "SLIKK STUDIO",
                "Structured workwear overshirt in indigo twill with twin chest flap pockets and corozo buttons.",
                new BigDecimal("2799.00"), 10, Gender.MEN, menJackets, 22,
                "S,M,L,XL", "Indigo,Slate Grey", "12oz Cotton Twill",
                false, true,
                List.of(
                        "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1487222477894-8943e31ef7b2?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Satin Bias-Cut Slip Dress", "satin-bias-cut-slip-dress", "SLIKK ATELIER",
                "Fluid bias-cut midi dress with adjustable rouleau straps and a subtle cowl neckline for day-to-night styling.",
                new BigDecimal("2899.00"), 20, Gender.WOMEN, womenDresses, 25,
                "XS,S,M,L", "Champagne,Crimson,Midnight Black", "Heavyweight Viscose Satin",
                true, true,
                List.of(
                        "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1539008835657-9e8e9680c956?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Sculpted Ribbed Co-ord Set", "sculpted-ribbed-coord-set", "SLIKK STUDIO",
                "Two-piece modal-ribbed crop tank and high-waisted flare pant set designed for effortless off-duty polish.",
                new BigDecimal("2599.00"), 30, Gender.WOMEN, womenDresses, 34,
                "XS,S,M,L,XL", "Oatmeal,Cocoa,Black", "Modal-Spandex Rib",
                true, true,
                List.of(
                        "https://images.unsplash.com/photo-1483985988655-71728e1935b8?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1496747611176-843222e1e57c?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Crisp Poplin Cropped Shirt", "crisp-poplin-cropped-shirt", "SLIKK STUDIO",
                "Architectural cropped button-down in crisp organic cotton poplin with elongated cuffs.",
                new BigDecimal("1699.00"), 15, Gender.WOMEN, womenTops, 40,
                "XS,S,M,L", "Optic White,Sky Blue,Striped Navy", "100% Cotton Poplin",
                false, true,
                List.of(
                        "https://images.unsplash.com/photo-1564257631407-4deb1f99d992?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1551163943-3f6a855d1153?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Corset Seam Halter Top", "corset-seam-halter-top", "SLIKK NIGHT",
                "Structured halter top with tonal boning seams and concealed side zip for a sculpted evening fit.",
                new BigDecimal("1399.00"), 10, Gender.WOMEN, womenTops, 19,
                "XS,S,M,L", "Black,Ivory,Cherry Red", "Cotton-Elastane Ponte",
                true, false,
                List.of(
                        "https://images.unsplash.com/photo-1509631179647-0177331693ae?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1529139574466-a303027c1d8b?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "90s Wide-Leg Vintage Jeans", "90s-wide-leg-vintage-jeans", "SLIKK DENIM",
                "High-rise full-length wide-leg denim washed for a lived-in 90s fade with zero-stretch structure.",
                new BigDecimal("2699.00"), 20, Gender.WOMEN, womenDenim, 32,
                "26,28,30,32,34", "Vintage Blue,Washed Black,Ecru", "100% Rigid Cotton Denim",
                true, true,
                List.of(
                        "https://images.unsplash.com/photo-1541099649105-f69ad21f3246?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1584370848010-d7fe6bc767ec?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "420 GSM Cloud Fleece Hoodie", "420-gsm-cloud-fleece-hoodie", "SLIKK CORE",
                "Double-lined hood, dropped shoulders, and ultra-plush 420 GSM brushed French terry built for daily rotation.",
                new BigDecimal("2999.00"), 25, Gender.UNISEX, unisexHoodies, 50,
                "XS,S,M,L,XL", "Heather Ash,Jet Black,Forest Green", "420 GSM Cotton Fleece",
                true, true,
                List.of(
                        "https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1578768079052-aa76e52ff62e?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Washed Zip-Up Studio Hoodie", "washed-zip-up-studio-hoodie", "SLIKK DROP",
                "Two-way metal zip hoodie with sun-faded pigment wash and boxy cropped proportions.",
                new BigDecimal("3199.00"), 15, Gender.UNISEX, unisexHoodies, 4,
                "S,M,L,XL", "Faded Charcoal,Washed Slate", "100% French Terry",
                false, true,
                List.of(
                        "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1509942774463-acf339cf87d5?auto=format&fit=crop&w=900&q=80"
                )
        );
    }

    private Category saveCategory(String name, String slug, Gender gender, String desc, String imageUrl) {
        Category c = new Category();
        c.setName(name);
        c.setSlug(slug);
        c.setGender(gender);
        c.setDescription(desc);
        c.setImageUrl(imageUrl);
        return categoryRepository.save(c);
    }

    private void saveProduct(
            String name, String slug, String brand, String description,
            BigDecimal price, int discountPercent, Gender gender, Category category,
            int stock, String sizes, String colors, String material,
            boolean featured, boolean trending, List<String> imageUrls
    ) {
        Product p = new Product();
        p.setName(name);
        p.setSlug(slug);
        p.setBrand(brand);
        p.setDescription(description);
        p.setPrice(price);
        p.setDiscountPercent(discountPercent);
        p.setGender(gender);
        p.setCategory(category);
        p.setStockQuantity(stock);
        p.setSizes(sizes);
        p.setColors(colors);
        p.setMaterial(material);
        p.setFeatured(featured);
        p.setTrending(trending);
        p.setActive(true);

        int idx = 0;
        for (String url : imageUrls) {
            ProductImage img = new ProductImage();
            img.setProduct(p);
            img.setImageUrl(url);
            img.setAltText(name);
            img.setPrimary(idx == 0);
            img.setDisplayOrder(idx++);
            p.getImages().add(img);
        }
        productRepository.save(p);
    }
}

